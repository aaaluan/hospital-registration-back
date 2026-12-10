package com.neuedu.hospital.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.mybatisflex.core.paginate.Page;
import com.neuedu.hospital.common.Result;
import com.neuedu.hospital.service.SysUserService;
import com.neuedu.hospital.vo.ResetPasswordForm;
import com.neuedu.hospital.vo.UserCreateForm;
import com.neuedu.hospital.vo.UserVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 账号管理接口，所有方法都只允许管理员调用。
 */
@RestController
@RequestMapping("/api/user")
public class SysUserController {

    private final SysUserService sysUserService;

    public SysUserController(SysUserService sysUserService) {
        this.sysUserService = sysUserService;
    }

    /**
     * 管理员给医生/患者开通账号。
     *
     * <p>@SaCheckRole("ADMIN") 由 SaInterceptor 在进入方法前校验：
     * 角色不匹配会抛 NotRoleException，被全局异常处理器转成 code=403。</p>
     */
    @SaCheckRole("ADMIN")
    @PostMapping
    public Result<Void> create(@Valid @RequestBody UserCreateForm form) {
        sysUserService.createUser(form);
        return Result.success();
    }

    /**
     * 账号分页查询。
     *
     * @param role    角色过滤：ADMIN / DOCTOR / PATIENT，可空
     * @param enabled 启用状态过滤，可空
     */
    @SaCheckRole("ADMIN")
    @GetMapping("/page")
    public Result<Page<UserVO>> page(Integer pageNo, Integer pageSize, String username,
                                     String role, Boolean enabled) {
        // 分页参数在 Controller 统一兜底，Service 不用再判断 null 和越界
        int no = (pageNo == null || pageNo < 1) ? 1 : pageNo;
        int size = (pageSize == null || pageSize < 1 || pageSize > 100) ? 10 : pageSize;
        return Result.success(sysUserService.pageUser(no, size, username, role, enabled));
    }

    /**
     * 启用/停用账号。
     */
    @SaCheckRole("ADMIN")
    @PutMapping("/{id}/enabled")
    public Result<Void> changeEnabled(@PathVariable Long id, @RequestParam Boolean enabled) {
        sysUserService.changeEnabled(id, enabled);
        return Result.success();
    }

    /**
     * 重置密码（管理员操作，不需要知道旧密码）。
     */
    @SaCheckRole("ADMIN")
    @PutMapping("/{id}/password")
    public Result<Void> resetPassword(@PathVariable Long id, @Valid @RequestBody ResetPasswordForm form) {
        sysUserService.resetPassword(id, form.getNewPassword());
        return Result.success();
    }
}
