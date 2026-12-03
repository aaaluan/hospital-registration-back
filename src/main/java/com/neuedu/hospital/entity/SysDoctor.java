package com.neuedu.hospital.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

/**
 * 医生表 sys_doctor。
 *
 * <p>医生与科室、职称是多对一关系：一个医生属于一个科室、有一个职称，
 * 所以这里存的是 deptId / titleId 两个外键，展示姓名时需要到 sys_dept、sys_title 翻译。</p>
 */
@Data
@Table("sys_doctor")
public class SysDoctor {

    /** 主键，数据库自增 */
    @Id(keyType = KeyType.Auto)
    private Long id;

    /** 关联的系统登录账号 id（暂未使用，后续做医生登录时用） */
    private Long userId;

    /** 所属科室 id，关联 sys_dept.id */
    private Long deptId;

    /** 职称 id，关联 sys_title.id，决定挂号费 */
    private Long titleId;

    /** 医生姓名 */
    private String doctorName;

    /** 性别 */
    private String gender;

    /** 擅长领域，前端展示用 */
    private String specialty;

    /** 个人简介 */
    private String intro;

    /** 是否启用：true=可接诊，false=停用 */
    private Boolean enabled;

    // // 表中为 timestamp without time zone，用 LocalDateTime 接收
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /** 逻辑删除标记：0=未删除，查询时框架自动追加 deleted=0 */
    @Column(isLogicDelete = true)
    private Integer deleted;

}
