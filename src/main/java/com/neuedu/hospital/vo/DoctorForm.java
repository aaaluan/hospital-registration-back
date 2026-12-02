package com.neuedu.hospital.vo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新增医生的请求表单。
 *
 * <p>只暴露调用方需要填的字段；id、enabled、deleted、创建时间等由后端生成，
 * 不放在表单里，避免前端随意指定。</p>
 */
@Data
public class DoctorForm {

    /** 所属科室 id，必须存在 */
    @NotNull(message = "科室不能为空")
    private Long deptId;

    /** 职称 id，必须存在 */
    @NotNull(message = "职称不能为空")
    private Long titleId;

    /** 医生姓名，不能为空白且最多 30 个字符（与库列 varchar(30) 对齐） */
    @NotBlank(message = "医生姓名不能为空")
    @Size(max = 30, message = "姓名最多30个字符")
    private String doctorName;

    /** 性别，库里是 varchar(4)，能容纳“男/女”等单字或双字值 */
    private String gender;

    /** 擅长领域，最多 200 个字符（与库列 varchar(200) 对齐） */
    @Size(max = 200, message = "擅长领域最多200个字符")
    private String specialty;

    /** 个人简介，库里是 text，长度不限 */
    private String intro;

}
