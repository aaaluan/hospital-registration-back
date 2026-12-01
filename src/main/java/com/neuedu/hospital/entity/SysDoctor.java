package com.neuedu.hospital.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Data
@Table("sys_doctor")
public class SysDoctor {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private  Long userId;
    private  Long deptId;
    private  Long titleId;
    private  String doctorName;
    private  String gender;
    private  String specialty;
    private  String  intro;
    private  Boolean enabled;
    // 表中为 timestamptz，必须用 OffsetDateTime 接收
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    @Column(isLogicDelete = true)
    private  Integer deleted;
}
