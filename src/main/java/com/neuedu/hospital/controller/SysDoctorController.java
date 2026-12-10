package com.neuedu.hospital.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.mybatisflex.core.paginate.Page;
import com.neuedu.hospital.common.Result;
import com.neuedu.hospital.service.SysDoctorService;
import com.neuedu.hospital.vo.DoctorForm;
import com.neuedu.hospital.vo.DoctorVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 医生管理接口。
 *
 * <p>Controller 负责协议层：接收 HTTP 参数、触发校验、调用 Service、包装 Result，
 * 业务规则（科室/职称是否存在、数据组装）都放在 Service 里。</p>
 */
@RestController
@RequestMapping("/api/doctor")
public class SysDoctorController {

    private final SysDoctorService sysDoctorService;

    /**
     * 构造器注入：final 字段 + 构造器参数，依赖不可变，也方便写单元测试。
     */
    public SysDoctorController(SysDoctorService sysDoctorService) {
        this.sysDoctorService = sysDoctorService;
    }

    /**
     * 分页查询医生。
     *
     * @param pageNo     页码，为空或小于 1 时按 1 处理
     * @param pageSize   每页条数，为空、越界时按 10 处理
     * @param deptId     科室过滤，可空
     * @param doctorName 姓名模糊查询，可空
     * @return 分页结果
     */
    @GetMapping("/page")
    public Result<Page<DoctorVO>> page(Integer pageNo, Integer pageSize, Long deptId, String doctorName) {
        // 在入口统一兜底分页参数，避免 Service 里出现 null 或负数
        int no = (pageNo == null || pageNo < 1) ? 1 : pageNo;
        int size = (pageSize == null || pageSize < 1 || pageSize > 100) ? 10 : pageSize;
        return Result.success(sysDoctorService.pageDoctor(no, size, deptId, doctorName));
    }

    /**
     * 新增医生。
     *
     * @param form 医生表单，@Valid 触发 DoctorForm 上的非空、长度等校验
     * @return 成功时 data 为 null
     */
    @SaCheckRole("ADMIN")
    @PostMapping
    public Result<Void> add(@Valid @RequestBody DoctorForm form) {
        sysDoctorService.createDoctor(form);
        return Result.success();
    }
    /**
     * 修改医生
     */
    @SaCheckRole("ADMIN")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id,@Valid @RequestBody DoctorForm form){
        sysDoctorService.updateDoctor(id,form);
        return Result.success();
    }

    /**
     * 逻辑删除医生
     */
    @SaCheckRole("ADMIN")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id){
        sysDoctorService.deleteDoctor(id);
        return Result.success();
    }

    /**
     * 启用/停用医生
     */

    @SaCheckRole("ADMIN")
    @PutMapping("/{id}/enabled")
    public Result<Void> changeEnabled(@PathVariable Long id,@RequestParam Boolean enabled){
        sysDoctorService.changeEnabled(id,enabled);
        return Result.success();
    }
}
