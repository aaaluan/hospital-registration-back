package com.neuedu.hospital.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.mybatisflex.core.paginate.Page;
import com.neuedu.hospital.common.Result;
import com.neuedu.hospital.entity.SysTitle;
import com.neuedu.hospital.service.SysTitleService;
import com.neuedu.hospital.vo.TitleForm;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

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

    /**
     * 新增职称
     */
    @SaCheckRole("ADMIN")
    @PostMapping
    public Result<Void> add(@Valid @RequestBody TitleForm form){
        sysTitleService.createTitle(form);
        return Result.success();
    }

    /**
     * 修改职称
     */
    @SaCheckRole("ADMIN")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id,@Valid @RequestBody TitleForm form){
        sysTitleService.updateTitle(id,form);
        return Result.success();
    }
    /**
     * 逻辑删除职称
     */
    @SaCheckRole("ADMIN")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id){
        sysTitleService.deleteTitle(id);
        return Result.success();
    }

}
