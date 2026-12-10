package com.neuedu.hospital.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.neuedu.hospital.common.exception.BusinessException;
import com.neuedu.hospital.entity.SysTitle;
import com.neuedu.hospital.mapper.SysDoctorMapper;
import com.neuedu.hospital.mapper.SysTitleMapper;
import com.neuedu.hospital.service.SysTitleService;
import com.neuedu.hospital.vo.TitleForm;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 职称业务实现。
 *
 * <p>职称数据基本是“字典表”，以查询为主：列表用于下拉框，分页用于后台维护。</p>
 */
@Service
public class SysTitleServiceImpl extends ServiceImpl<SysTitleMapper, SysTitle> implements SysTitleService {
    private final SysDoctorMapper doctorMapper;
    public SysTitleServiceImpl (SysDoctorMapper doctorMapper){
        this.doctorMapper = doctorMapper;
    }

    /**
     * 查询职称列表（不分页）。
     *
     * @param titleName 职称名模糊匹配，可空
     * @return 职称列表
     */
    @Override
    @Cacheable(value = "title", key = "'list:' + (#titleName == null ? '' : #titleName)")
    public List<SysTitle> listTitle(String titleName) {
        return list(buildWrapper(titleName));
    }

    /**
     * 分页查询职称。
     *
     * @param pageNo    页码
     * @param pageSize  每页条数
     * @param titleName 职称名模糊匹配，可空
     * @return 分页结果
     */
    @Override
    public Page<SysTitle> pageTitle(int pageNo, int pageSize, String titleName) {
        return page(Page.of(pageNo, pageSize), buildWrapper(titleName));
    }
    /**
     * 新增职称:名称查重后插入
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "title", allEntries = true)
    public void createTitle(TitleForm form ){
        ensureNameUnique(form.getTitleName(),null);

        SysTitle title =new SysTitle();
        title.setTitleName(form.getTitleName());
        title.setTitleLevel(form.getTitleLevel());
        title.setRegFee(form.getRegFee());
        title.setCreateTime(LocalDateTime.now());
        title.setUpdateTime(LocalDateTime.now());
        // 并发兜底：两个请求同时通过上面的查重时，后到的那个会被数据库唯一索引 uk_title_name 拦下，
        // 抛 DuplicateKeyException；这里翻译成业务异常，否则前端看到的是 500
        try {
            save(title);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("职称名称已存在");
        }
    }

    /**
     * 修改职称
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "title", allEntries = true)
    public void updateTitle(Long id,TitleForm form ){
        SysTitle title = getById(id);
        if (title == null){
            throw new BusinessException("职称不存在");
        }
        ensureNameUnique(form.getTitleName(),id);
        title.setTitleName(form.getTitleName());
        title.setTitleLevel(form.getTitleLevel());
        title.setRegFee(form.getRegFee());
        title.setUpdateTime(LocalDateTime.now());
        // 改名的并发兜底：另一个请求刚好插入同名职称时，同样由唯一索引拦下
        try {
            updateById(title);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("职称名称已存在");
        }
    }

    /**
     * 逻辑删除职称
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "title", allEntries = true)
    public void  deleteTitle(Long id){
        if (getById(id)==null){
            throw new BusinessException("职称不存在");
        }

        long doctors = doctorMapper.selectCountByQuery(
                QueryWrapper.create().eq("title_id",id)
        );
        if (doctors>0){
            throw new BusinessException("该职称下还有医生,不能删除");
        }
        removeById(id);
    }
    /**
     * 职称名称查重
     */
    private void ensureNameUnique(String titleName,Long excludeId){
        long sameName = count(QueryWrapper.create()
                .eq("title_name",titleName)
                .ne("id",excludeId,excludeId !=null)
        );
        if (sameName>0){
            throw new BusinessException("职称名称已存在");
        }
    }

    /**
     * 列表和分页共用同一套查询条件，避免两处 SQL 条件不一致。
     *
     * <p>按 title_level 升序（级别数字越小职称越高），再加 id 兜底，
     * 保证 level 相同时排序结果稳定。</p>
     */
    private QueryWrapper buildWrapper(String titleName) {
        return QueryWrapper.create()
                .like("title_name", titleName, StringUtils.hasText(titleName))
                .orderBy("title_level", true)
                .orderBy("id", true);
    }



}
