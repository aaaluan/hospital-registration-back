package com.neuedu.hospital.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 挂号记录表 sys_registration。
 *
 * <p>一条记录 = 一次挂号。它把“患者、排班、号源、医生、科室、费用”这几样东西
 * 在挂号那一刻“快照”下来：即使以后号源被释放、排班被停诊，
 * 这条流水仍然是完整可查的，这是业务流水表和实时状态表的关键区别。</p>
 *
 * <p>状态说明：
 * 0=锁定中（等待确认），1=已挂号，2=已取消，3=已过期（锁超时被系统释放）。</p>
 */
@Data
@Table("sys_registration")
public class SysRegistration {

    /** 主键，数据库自增 */
    @Id(keyType = KeyType.Auto)
    private Long id;

    /** 患者 id，关联 sys_patient.id */
    private Long patientId;

    /** 排班 id，关联 sys_schedule.id */
    private Long scheduleId;

    /** 号源 id，关联 sys_slot.id；唯一索引 uk_reg_slot 保证一个号只有一条有效记录 */
    private Long slotId;

    /** 医生 id（冗余保存，避免以后查流水还要绕排班表） */
    private Long doctorId;

    /** 科室 id（同上，冗余保存） */
    private Long deptId;

    /** 挂号费快照：按挂号当时的职称价格记录，之后调价不影响历史单 */
    private BigDecimal regFee;

    /** 状态：0=锁定中，1=已挂号，2=已取消，3=已过期 */
    private Integer status;

    /** 创建时间（即下单时间） */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

}
