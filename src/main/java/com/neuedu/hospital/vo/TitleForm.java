package com.neuedu.hospital.vo;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TitleForm {
    @NotBlank(message = "职称名称不能为空")
    @Size(max = 30,message = "职称名称最多30个字符")
    private String titleName;
    @NotNull(message = "职称级别不能为空")
    private Integer titleLevel;
    @NotNull(message = "挂号费不能为空")
    @DecimalMin(value = "0",message = "挂号费不能为负数")
    private BigDecimal regFee;
}
