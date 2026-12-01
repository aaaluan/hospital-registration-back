package com.neuedu.hospital.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.service.IService;
import com.neuedu.hospital.entity.SysTitle;

import java.util.List;

/**
 * 职称业务接口
 */
public interface SysTitleService extends IService<SysTitle> {

    /**
     * 查询职称列表
     */
    List<SysTitle> listTitle(String titleName);

    /**
     * 分页查询职称
     */
    Page<SysTitle> pageTitle(int pageNo, int pageSize, String titleName);

}
