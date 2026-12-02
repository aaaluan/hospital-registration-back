package com.neuedu.hospital.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 排班表 sys_schedule。
 *
 * <p>一条记录代表「某个医生 + 某一天 + 某个半天」的一次出诊安排，
 * 例如：张医生 2026-12-03 上午出诊，放 30 个号。</p>
 *
 * <p>排班是号源的“父”：创建排班时会同时生成 N 条号源（sys_slot），
 * 所以新增排班必须放在同一个事务里，否则可能出现“有排班、没号源”的脏数据。</p>
 */
@Data
@Table("sys_schedule")
public class SysSchedule {

    /** 主键，KeyType.Auto 表示交给数据库自增（对应 bigserial 序列） */
    @Id(keyType = KeyType.Auto)
    private Long id;

    /** 出诊医生 id，关联 sys_doctor.id */
    private Long doctorId;

    /** 出诊日期，对应库里的 date 列，只精确到天，不含时分秒 */
    private LocalDate workDate;

    /** 时段：1=上午，2=下午。库里没有枚举约束，取值合法性靠 ScheduleForm 上的校验保证 */
    private Integer period;

    /** 该时段放出的号源总数 */
    private Integer total;

    /** 剩余可挂号数：患者挂号时减 1，退号时加 1，与 total 配合表示号源使用情况 */
    private Integer remain;

    /** 排班状态：1=正常出诊，0=已停诊。停诊后不应再放出新号 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 逻辑删除标记：0=未删除。标注 isLogicDelete 后，MyBatis-Flex 会自动在查询条件里追加 deleted=0 */
    @Column(isLogicDelete = true)
    private Integer deleted;

}
