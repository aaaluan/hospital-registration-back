package com.neuedu.hospital.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 医生列表的展示对象。
 *
 * <p>sys_doctor 表里只有 deptId、titleId 两个数字，
 * 前端却要显示科室名、职称名和挂号费，所以这里把关联查询后的结果一并返回。</p>
 */
@Data
public class DoctorVO {

    /** 医生 id */
    private Long id;

    /** 医生姓名 */
    private String doctorName;

    /** 性别 */
    private String gender;

    /** 科室 id */
    private Long deptId;

    /** 科室名称，由 sys_dept 关联得到 */
    private String deptName;

    /** 职称 id */
    private Long titleId;

    /** 职称名称，由 sys_title 关联得到 */
    private String titleName;

    /** 挂号费，来自职称表；金额用 BigDecimal 避免浮点误差 */
    private BigDecimal regFee;

    /** 擅长领域 */
    private String specialty;

    /** 是否启用 */
    private Boolean enabled;

}
