package com.neuedu.hospital.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * 职称表 sys_title
 */
@Data
@Table("sys_title")
public class SysTitle {

    @Id(keyType = KeyType.Auto)
    private Long id;

    /** 职称名称，如主任医师 */
    private String titleName;

    /** 职称级别，数字越小级别越高 */
    private Integer titleLevel;

    /** 挂号费 */
    private BigDecimal regFee;

    /** 表中为 timestamptz，必须用 OffsetDateTime 接收 */
    private OffsetDateTime createTime;

    private OffsetDateTime updateTime;

    @Column(isLogicDelete = true)
    private Integer deleted;

}
