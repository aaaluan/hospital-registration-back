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
 * 职称业务实现
 */
@Service
public class SysTitleServiceImpl extends ServiceImpl<SysTitleMapper, SysTitle> implements SysTitleService {

    @Override
    public List<SysTitle> listTitle(String titleName) {
        return list(buildWrapper(titleName));
    }

    @Override
    public Page<SysTitle> pageTitle(int pageNo, int pageSize, String titleName) {
        return page(Page.of(pageNo, pageSize), buildWrapper(titleName));
    }

    private QueryWrapper buildWrapper(String titleName) {
        return QueryWrapper.create()
                .like("title_name", titleName, StringUtils.hasText(titleName))
                .orderBy("title_level", true)
                .orderBy("id", true);
    }

}
