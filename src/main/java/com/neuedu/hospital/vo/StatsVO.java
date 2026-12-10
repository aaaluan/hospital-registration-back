package com.neuedu.hospital.vo;

import lombok.Data;

/**
 * 首页数据看板统计结果。
 *
 * <p>所有字段都是“当前登录人可见范围”内的数字：
 * 管理员看全院，医生只看自己的排班与挂号，患者只看自己的挂号。</p>
 */
@Data
public class StatsVO {

    /** 启用中的科室数 */
    private Long deptCount;

    /** 启用中的医生数 */
    private Long doctorCount;

    /** 今日出诊排班数 */
    private Long scheduleTodayCount;

    /** 今日新增挂号数（包含待确认和已挂号） */
    private Long registrationTodayCount;

    /** 待确认挂号单数 */
    private Long pendingCount;

    /** 历史挂号单总数 */
    private Long totalRegistrationCount;

}
