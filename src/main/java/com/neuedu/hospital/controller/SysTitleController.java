package com.neuedu.hospital.controller;

import com.mybatisflex.core.paginate.Page;
import com.neuedu.hospital.common.Result;
import com.neuedu.hospital.entity.SysTitle;
import com.neuedu.hospital.service.SysTitleService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 职称接口
 */
@RestController
@RequestMapping("/api/title")
public class SysTitleController {

    private final SysTitleService sysTitleService;

    public SysTitleController(SysTitleService sysTitleService) {
        this.sysTitleService = sysTitleService;
    }

    /**
     * 职称列表（下拉框用）
     */
    @GetMapping("/list")
    public Result<List<SysTitle>> list(String titleName) {
        return Result.success(sysTitleService.listTitle(titleName));
    }

    /**
     * 分页查询职称
     */
    @GetMapping("/page")
    public Result<Page<SysTitle>> page(Integer pageNo, Integer pageSize, String titleName) {
        int no = (pageNo == null || pageNo < 1) ? 1 : pageNo;
        int size = (pageSize == null || pageSize < 1 || pageSize > 100) ? 10 : pageSize;
        return Result.success(sysTitleService.pageTitle(no, size, titleName));
    }

}
