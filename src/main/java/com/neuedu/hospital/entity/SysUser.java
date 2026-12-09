package com.neuedu.hospital.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户表 sys_user。
 *
 * <p>一个账号三种角色：ADMIN=管理员，DOCTOR=医生，PATIENT=患者。
 * 医生/患者通过 doctor_id、patient_id 关联业务表，管理员这两个字段为空。</p>
 */
@Data
@Table("sys_user")
public class SysUser {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private String username;

    private String password;

    private String salt;

    private String realName;

    private String role;

    private  Long doctorId;

    private Long patientId;

    private Boolean enabled;

    @Column(isLogicDelete = true)
    private Integer deleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

}
