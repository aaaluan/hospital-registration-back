package com.neuedu.hospital.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.neuedu.hospital.common.exception.BusinessException;
import com.neuedu.hospital.entity.SysDept;
import com.neuedu.hospital.mapper.SysDeptMapper;
import com.neuedu.hospital.service.SysDeptService;
import com.neuedu.hospital.vo.DeptForm;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 科室业务实现。
 *
 * <p>提供科室分页查询与新增；新增时需要保证科室编码不重复。</p>
 */
@Service
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDept> implements SysDeptService {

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

}
