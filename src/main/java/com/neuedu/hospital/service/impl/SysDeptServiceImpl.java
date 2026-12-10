package com.neuedu.hospital.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.neuedu.hospital.common.exception.BusinessException;
import com.neuedu.hospital.entity.SysDept;
import com.neuedu.hospital.mapper.SysDeptMapper;
import com.neuedu.hospital.mapper.SysDoctorMapper;
import com.neuedu.hospital.service.SysDeptService;
import com.neuedu.hospital.vo.DeptForm;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 科室业务实现。
 *
 * <p>提供科室分页查询与新增；新增时需要保证科室编码不重复。</p>
 */
@Service
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDept> implements SysDeptService {
    private  final SysDoctorMapper doctorMapper;
    public SysDeptServiceImpl(SysDoctorMapper doctorMapper){
        this.doctorMapper= doctorMapper;
    }

    /**
     * 分页查询科室。
     *
     * @param pageNo   页码，从 1 开始
     * @param pageSize 每页条数
     * @param deptName 科室名模糊匹配，null/空白表示不过滤
     * @return 分页结果
     */
    @Override
    public Page<SysDept> pageDept(int pageNo, int pageSize, String deptName) {
        // 按 sort_no 升序：数字越小越靠前，让“热门/重点科室”能排到前面；
        // 前端拖拽排序时只改 sort_no，不动物理主键
        QueryWrapper wrapper = QueryWrapper.create().orderBy("sort_no", true);
        // StringUtils.hasText 同时判 null、空串和纯空格，比 != null 更安全
        if (StringUtils.hasText(deptName)) {
            wrapper.like("dept_name", deptName);
        }
        return page(Page.of(pageNo, pageSize), wrapper);
    }

    /**
     * 新增科室。
     *
     * <p>事务边界：先做编码查重再插入，两步放在同一事务里；
     * 注意查重只是给用户友好提示，真正的并发防护由数据库部分唯一索引 uk_dept_code 兜底。</p>
     *
     * @param form 科室表单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "dept", key = "'list'")
    public void createDept(DeptForm form) {
        // 唯一性校验：同一科室编码只允许存在一条未删除记录
        long exists = count(QueryWrapper.create().eq("dept_code", form.getDeptCode()));
        if (exists > 0) {
            throw new BusinessException("科室编码已存在");
        }

        SysDept dept = new SysDept();
        dept.setDeptName(form.getDeptName());
        dept.setDeptCode(form.getDeptCode());
        dept.setLocation(form.getLocation());
        // 新科室默认启用
        dept.setEnabled(true);
        // 未指定排序号时给 999，让它排在已指定顺序的科室后面
        dept.setSortNo(form.getSortNo() == null ? 999 : form.getSortNo());
        // 库里虽有 default now()，显式赋值让“业务时间”由应用决定，换库也不受影响
        dept.setCreateTime(LocalDateTime.now());
        dept.setUpdateTime(LocalDateTime.now());
        // 并发时两个请求可能都通过了上面的 count 检查，
        // 后到的那个会被数据库唯一索引拦下并抛 DuplicateKeyException，
        // 这里翻译成业务提示，避免前端看到 500
        try {
            save(dept);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("科室编码已存在");
        }
    }
    /**
     * 修改科室
     * 流程：查存在-》编码查重（排除自己）-》覆盖允许修改的字段-》写库
     * 编码查重只是友好提示，最终由uk_dept_code唯一索引兜底
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "dept", key = "'list'")
    public void updateDept(Long id,DeptForm form ){
        SysDept dept =getById(id);
        if(dept == null){
            throw new BusinessException("科室不存在");
        }
        // 方法名是小写 count；查重时排除自己，否则“只改名称不改编码”会被误判重复
        long sameCode = count(QueryWrapper.create()
                .eq("dept_code", form.getDeptCode())
                .ne("id", id)
        );
        if(sameCode >0){
            throw new BusinessException("科室编码已存在");
        }
        dept.setDeptName(form.getDeptName());
        dept.setDeptCode(form.getDeptCode());
        if (form.getLocation()!=null){
            dept.setLocation(form.getLocation());
        }
        if(form.getSortNo()!=null){
            dept.setSortNo(form.getSortNo());
        }
        dept.setUpdateTime(LocalDateTime.now());
        try{
            updateById(dept);
        }catch (DuplicateKeyException e){
            throw new BusinessException("科室编码已存在");
        }
    }
/**
 * 逻辑删除科室

 */
@Override
    @Transactional(rollbackFor = Exception.class)
@CacheEvict(value = "dept", key = "'list'")
    public void deleteDept(Long id){
    if(getById(id)==null){
        throw new BusinessException("科室不存在");
    }
    long doctors = doctorMapper.selectCountByQuery(
            QueryWrapper.create().eq("dept_id",id)
    );
    if (doctors>0){
        throw new BusinessException("该科室下还有医生,不能删除");
    }
    removeById(id);
}

/**
 * 启用/停用科室
 */
@Override
@CacheEvict(value = "dept", key = "'list'")
    public void changeEnabled(Long id,Boolean enabled){
    SysDept dept = getById(id);
    if (dept==null){
        throw new BusinessException("科室不存在");
    }
    dept.setEnabled(enabled);
    dept.setUpdateTime(LocalDateTime.now());
    updateById(dept);
}

    /**
     * 科室下拉列表。
     *
     * <p>@Cacheable：第一次调用会执行方法体并查库，然后把返回值写进 Redis；
     * 之后 30 分钟内再调用，方法体根本不会执行，直接从 Redis 返回。</p>
     *
     * <p>key 固定写 'list'，最终 Redis 里的键是 dept::list。</p>
     */
    @Override
    @Cacheable(value = "dept", key = "'list'")
    public List<SysDept> listDept(){
        //下拉框只显示启用中的科室，停用的不参与挂号
        return list(QueryWrapper.create()
                .eq("enabled",true)
                .orderBy("sort_no",true)
        );
    }

}
