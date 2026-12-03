package com.neuedu.hospital.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 挂号记录的展示对象。
 *
 * <p>挂号表里只存了一堆 id，前端列表要显示“谁、哪天、哪个医生、几号、多少钱”，
 * 所以这里把关联查询后的结果拼装好一次性返回。</p>
 */
@Data
public class RegistrationVO {

    /** 挂号单 id */
    private Long id;

    /** 患者姓名 */
    private String patientName;

    /** 身份证号 */
    private String idCard;

    /** 医生姓名 */
    private String doctorName;

    /** 科室名称 */
    private String deptName;

    /** 就诊日期 */
    private java.time.LocalDate workDate;

    /** 时段：1=上午，2=下午 */
    private Integer period;

    /** 时段文案 */
    private String periodText;

    /** 号序 */
    private Integer seqNo;

    /** 挂号费 */
    private BigDecimal regFee;

    /** 状态值：0=锁定中，1=已挂号，2=已取消，3=已过期 */
    private Integer status;

    /** 状态文案，前端直接展示 */
    private String statusText;

    /** 下单时间 */
    private LocalDateTime createTime;

}
