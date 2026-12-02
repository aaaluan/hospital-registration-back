package com.neuedu.hospital.vo;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 新增职称的请求表单（当前尚未被 Controller 使用，为后续职称维护接口预留）。
 */
@Data
public class TitleForm {

    /** 职称名称，如主任医师；与库列 varchar(30) 对齐 */
    @NotBlank(message = "职称名称不能为空")
    @Size(max = 30, message = "职称名称最多30个字符")
    private String titleName;

    /** 职称级别，数字越小级别越高；用于列表排序 */
    @NotNull(message = "职称级别不能为空")
    private Integer titleLevel;

    /** 挂号费，不允许为负；用 BigDecimal 表示金额避免浮点误差 */
    @NotNull(message = "挂号费不能为空")
    @DecimalMin(value = "0", message = "挂号费不能为负数")
    private BigDecimal regFee;

}
