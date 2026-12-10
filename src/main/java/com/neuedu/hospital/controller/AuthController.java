package com.neuedu.hospital.controller;

import com.neuedu.hospital.common.Result;
import com.neuedu.hospital.service.SysUserService;
import com.neuedu.hospital.vo.ChangePasswordForm;
import com.neuedu.hospital.vo.LoginForm;
import com.neuedu.hospital.vo.LoginVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
private final SysUserService sysUserService;
public AuthController(SysUserService sysUserService){
    this.sysUserService= sysUserService;
}

    /**
     * 登录。
     *
     * @param form 用户名 + 明文密码
     * @return token 与用户信息
     */
@PostMapping("/login")
    public Result<LoginVO> login (@Valid @RequestBody LoginForm form){
    return Result.success(sysUserService.login(form));
}
    /**
     * 修改当前登录人的密码。
     *
     * @param form 原密码 + 新密码
     */
    @PostMapping("/change-password")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordForm form) {
        sysUserService.changePassword(form.getOldPassword(), form.getNewPassword());
        return Result.success();
    }

    /**
     * 退出登录：Sa-Token 注销当前 token。
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        sysUserService.logout();
        return Result.success();
    }
}
