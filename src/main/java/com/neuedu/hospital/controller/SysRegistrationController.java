package com.neuedu.hospital.controller;

import com.mybatisflex.core.paginate.Page;
import com.neuedu.hospital.common.Result;
import com.neuedu.hospital.service.SysRegistrationService;
import com.neuedu.hospital.vo.LockVO;
import com.neuedu.hospital.vo.RegistrationForm;
import com.neuedu.hospital.vo.RegistrationVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 挂号接口。
 *
 * <p>下单和确认拆成两个接口：锁号成功后前端显示“请在 10 分钟内确认”，
 * 用户确认才真正挂号；不确认就由定时任务自动释放。</p>
 */
@RestController
@RequestMapping("/api/registration")
public class SysRegistrationController {

    private final SysRegistrationService sysRegistrationService;

    public SysRegistrationController(SysRegistrationService sysRegistrationService) {
        this.sysRegistrationService = sysRegistrationService;
    }

    /**
     * 锁号。
     *
     * @param form 患者信息 + 排班 id
     * @return 挂号单 id、号源 id、号序、过期时间
     */
    @PostMapping("/lock")
    public Result<LockVO> lock(@Valid @RequestBody RegistrationForm form) {
        return Result.success(sysRegistrationService.lock(form));
    }

    /**
     * 确认挂号。
     *
     * @param id 挂号单 id
     */
    @PostMapping("/{id}/confirm")
    public Result<Void> confirm(@PathVariable Long id) {
        sysRegistrationService.confirm(id);
        return Result.success();
    }

    /**
     * 取消挂号（释放号源）。
     *
     * @param id 挂号单 id
     */
    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        sysRegistrationService.cancel(id);
        return Result.success();
    }

    /**
     * 分页查询挂号记录。
     *
     * @param pageNo   页码，为空或小于 1 按 1 处理
     * @param pageSize 每页条数，为空或越界按 10 处理
     * @param status   状态过滤：0=待确认，1=已挂号，2=已取消，3=已过期；不传表示全部
     */
    @GetMapping("/page")
    public Result<Page<RegistrationVO>> page(Integer pageNo, Integer pageSize, Integer status) {
        int no = (pageNo == null || pageNo < 1) ? 1 : pageNo;
        int size = (pageSize == null || pageSize < 1 || pageSize > 100) ? 10 : pageSize;
        return Result.success(sysRegistrationService.pageRegistration(no, size, status));
    }

    /**
     * 查询单条挂号详情（确认页、详情页用）。
     *
     * @param id 挂号单 id
     */

    @GetMapping("/{id}")
    public Result<RegistrationVO> detail(@PathVariable Long id){
        return Result.success(sysRegistrationService.getRegistration(id));
    }

}
