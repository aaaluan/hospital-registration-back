package com.neuedu.hospital.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.neuedu.hospital.entity.SysTitle;
import com.neuedu.hospital.mapper.SysTitleMapper;
import com.neuedu.hospital.service.SysTitleService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 职称业务实现。
 *
 * <p>职称数据基本是“字典表”，以查询为主：列表用于下拉框，分页用于后台维护。</p>
 */
@Service
public class SysTitleServiceImpl extends ServiceImpl<SysTitleMapper, SysTitle> implements SysTitleService {

    /**
     * 查询职称列表（不分页）。
     *
     * @param titleName 职称名模糊匹配，可空
     * @return 职称列表
     */
    @Override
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
