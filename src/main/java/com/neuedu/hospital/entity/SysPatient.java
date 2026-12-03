package com.neuedu.hospital.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 患者表 sys_patient。
 *
 * <p>挂号必须先有“人”。同一身份证只允许建档一次（uk_patient_id_card），
 * 所以挂号时先按身份证查，查到就复用，查不到才新建。</p>
 */
@Data
@Table("sys_patient")
public class SysPatient {

    /** 主键，数据库自增 */
    @Id(keyType = KeyType.Auto)
    private Long id;

    /** 姓名 */
    private String name;

    /** 身份证号：业务唯一标识，建档去重就靠它 */
    private String idCard;

    /** 手机号，用于通知 */
    private String phone;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

}
