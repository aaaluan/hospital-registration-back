package com.neuedu.hospital.vo;

import lombok.Data;

import java.time.LocalDate;
import java.util.Date;

/**
 * 排班列表的展示对象。
 *
 * <p>前端需要直接显示医生姓名、科室名和“上午/下午”文案，
 * 而 sys_schedule 表里只存了 doctorId 和 period 两个数字，
 * 因此这里额外提供 doctorName、deptName、periodText 三个“翻译后”的字段。</p>
 */
@Data
public class ScheduleVO {

    /** 排班 id */
    private Long id;

    /** 医生 id */
    private Long doctorId;

    /** 医生姓名，由 sys_doctor 关联查询得到 */
    private String doctorName;

    /** 科室名称，由医生所属科室关联查询得到 */
    private String deptName;

    /** 出诊日期 */
    private LocalDate workDate;

    /** 时段原始值：1=上午，2=下午 */
    private Integer period;

    /** 时段中文文案，供前端直接展示，免去前端再做 if/else */
    private String periodText;

    /** 号源总数 */
    private Integer total;

    /** 剩余号数 */
    private Integer remain;

    /** 排班状态：1=正常，0=停诊 */
    private Integer status;

}
