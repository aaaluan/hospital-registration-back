package com.neuedu.hospital.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 职称展示对象（当前尚未被 Controller 使用，为后续职称维护接口预留）。
 *
 * <p>与实体相比只去掉创建时间、更新时间、逻辑删除等内部字段。</p>
 */
@Data
public class TitleVO {

    /** 职称 id */
    private Long id;

    /** 职称名称 */
    private String titleName;

    /** 职称级别，数字越小级别越高 */
    private Integer titleLevel;

    /** 挂号费 */
    private BigDecimal regFee;

}
