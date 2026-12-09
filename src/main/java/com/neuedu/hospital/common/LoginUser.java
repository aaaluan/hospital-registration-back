package com.neuedu.hospital.common;

import lombok.Data;

import java.time.LocalDateTime;


/**
 * 登录会话对象：保存 token 对应的用户信息。
 *
 * <p>后续 Controller 想拿当前登录人，可以从 request 属性 "loginUser" 里取。</p>
 */
@Data
public class LoginUser {
private Long userId;
private String username;
private String role;
private Long doctorId;
private Long patientId;
private LocalDateTime expireAt;

}
