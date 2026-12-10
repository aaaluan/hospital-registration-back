package com.neuedu.hospital.vo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理员开通账号的请求表单。
 */
@Data
public class UserCreateForm {
    @NotBlank(message = "用户名不能为空")
    @Size(max = 50,message = "用户名不能超过50个字符")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6,max = 32,message = "密码长度必须在 6~32 位之间")
    private String password;
    /** 角色：DOCTOR=医生，PATIENT=患者（管理员账号不通过接口创建） */
    @NotBlank(message = "角色不能为空")
    private String role;


    /** 医生账号必须绑定一个医生 id */
    private Long doctorId;

    /** 患者账号绑定患者 id（患者模块暂未建，可以先不传） */
    private Long patientId;

    /** 真实姓名，不传就用用户名兜底 */
    private String realName;


}
