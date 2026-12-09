package com.neuedu.hospital.vo;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginForm {
    /**
     * 登录密码
     */
    @NotBlank(message = "用户名不能为空")
    private String username;
    /**
     * 明文密码.服务端转MD5后与库里的值比较
     */

    @NotBlank(message = "密码不能为空")
    private  String password;
}
