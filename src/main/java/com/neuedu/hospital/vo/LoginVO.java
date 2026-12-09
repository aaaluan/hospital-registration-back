package com.neuedu.hospital.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 登录成功后的返回对象。
 *
 * <p>注意：这里绝不能返回 password 字段；前端后续每次请求带上 token 即可。</p>
 */
@Data
public class LoginVO {
/** 访问令牌，后续请求放在请求头：satoken: {token} */
private String token;
private Long userId;
private String userName;
private String realName;
/**ADMIN/DOCTOR/PATIENT */
private String role;
private  Long doctorId;
private Long patientId;
/**
 * token过期时间
 */
private LocalDateTime expireAt;

}
