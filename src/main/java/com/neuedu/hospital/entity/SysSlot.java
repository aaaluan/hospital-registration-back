package com.neuedu.hospital.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 号源表 sys_slot。
 *
 * <p>号源是排班的“子记录”：一个排班放 30 个号，就对应 30 条号源，
 * 每条号源代表一个可被患者占用的具体号（seq_no 从 1 到 total）。</p>
 */
@Data
@Table("sys_slot")
public class SysSlot {

    /** 主键，数据库自增 */
    @Id(keyType = KeyType.Auto)
    private Long id;

    /** 所属排班 id，关联 sys_schedule.id（对应库列 schedule_id） */
    private Long scheduleId;

    /** 号序：第几个号，从 1 开始，与 schedule_id 组成唯一键 uk_slot */
    private Integer seqNo;

    /** 号源状态：0=可挂号，1=已锁定/已占用（具体取值含义由挂号业务约定） */
    private Integer status;

    /** 锁定过期时间：患者下单后号源被临时锁定，超过该时间未支付则应释放 */
    private LocalDateTime lockExpire;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

}
