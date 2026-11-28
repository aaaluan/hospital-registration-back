package com.neuedu.hospital.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 科室表 sys_dept
 */
@Data
@Table("sys_dept")
public class SysDept {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private String deptName;

    private String deptCode;

    private String location;

    private Boolean enabled;

    private Integer sortNo;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @Column(isLogicDelete = true)
    private Integer deleted;

}
