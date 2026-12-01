package com.neuedu.hospital.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TitleVO {
    private Long id;
    private String titleName;
    private Integer titleLevel;
    private BigDecimal regFee;

}
