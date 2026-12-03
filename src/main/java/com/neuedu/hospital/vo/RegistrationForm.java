package com.neuedu.hospital.vo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 挂号下单（锁号）的请求表单。
 *
 * <p>患者信息随挂号一起提交：系统按身份证查，查不到就自动建档，
 * 这样前端不需要先调“新增患者”再调“挂号”，少一次交互、也少一次失败点。</p>
 */
@Data
public class RegistrationForm {

    /** 患者姓名 */
    @NotBlank(message = "患者姓名不能为空")
    @Size(max = 30, message = "姓名最多30个字符")
    private String patientName;

    /** 身份证号：建档去重的依据，必填 */
    @NotBlank(message = "身份证号不能为空")
    @Size(max = 18, message = "身份证号最多18个字符")
    private String idCard;

    /** 手机号 */
    @Size(max = 20, message = "手机号最多20个字符")
    private String phone;

    /** 要挂的排班 id */
    @NotNull(message = "排班不能为空")
    private Long scheduleId;

}
