package com.neuedu.hospital.vo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 修改密码表单。当前登录人修改自己的密码，需要校验原密码。
 */
@Data
public class ChangePasswordForm {

    @NotBlank(message = "请输入原密码")
    private String oldPassword;

    @NotBlank(message = "请输入新密码")
    @Size(min = 6, max = 32, message = "新密码长度必须在 6~32 位之间")
    private String newPassword;

}
