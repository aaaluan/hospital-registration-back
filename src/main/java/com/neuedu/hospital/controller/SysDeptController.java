package com.neuedu.hospital.controller;

import com.mybatisflex.core.paginate.Page;
import com.neuedu.hospital.common.Result;
import com.neuedu.hospital.entity.SysDept;
import com.neuedu.hospital.service.SysDeptService;
import com.neuedu.hospital.vo.DeptForm;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 科室管理接口
 */
@RestController
@RequestMapping("/api/dept")
public class SysDeptController {

    private final SysDeptService sysDeptService;

    public SysDeptController(SysDeptService sysDeptService) {
        this.sysDeptService = sysDeptService;
    }

    /**
     * 分页查询科室
     */
    @GetMapping("/page")
    public Result<Page<SysDept>> page(Integer pageNo, Integer pageSize, String deptName) {
        int no = (pageNo == null || pageNo < 1) ? 1 : pageNo;
        int size = (pageSize == null || pageSize < 1 || pageSize > 100) ? 10 : pageSize;
        return Result.success(sysDeptService.pageDept(no, size, deptName));
    }

    /**
     * 新增科室
     */
    @PostMapping
    public Result<Void> add(@Valid @RequestBody DeptForm form) {
        sysDeptService.createDept(form);
        return Result.success();
    }

    /**
     * 修改科室
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id,@Valid @RequestBody DeptForm form ){
        sysDeptService.updateDept(id,form);
        return Result.success();
    }

    /**
     * 逻辑删除科室
     */
@DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id){
    sysDeptService.deleteDept(id);
    return Result.success();
}

/**
 * 启用/停用科室
 */
@PutMapping("/{id}/enabled")
    public Result<Void> changeEnabled(@PathVariable Long id,@RequestParam Boolean enabled){
    sysDeptService.changeEnabled(id,enabled);
    return Result.success();
}

}
