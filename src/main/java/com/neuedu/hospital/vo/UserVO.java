package com.neuedu.hospital.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 账号列表展示对象。
 *
 * <p>故意不包含 password、salt：实体的这两个字段是敏感数据，
 * 直接返回 SysUser 会把密码哈希一起交给前端。</p>
 */
@Data
public class UserVO {

    private Long id;

    private String username;

    private String realName;

    /** ADMIN / DOCTOR / PATIENT */
    private String role;

    /** 医生账号绑定的医生 id，其他角色为空 */
    private Long doctorId;

    /** 患者账号绑定的患者 id，其他角色为空 */
    private Long patientId;

    private Boolean enabled;

    private LocalDateTime createTime;
}
