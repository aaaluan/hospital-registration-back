package com.neuedu.hospital.vo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DoctorForm {
    @NotNull(message = "科室不能为空")
    private  Long deptId;
    @NotNull(message = "职称不能为空")
    private  Long titleId;
    @NotBlank(message = "医生姓名不能为空")
    @Size(max = 30 ,message = "姓名最多30个字符")
    private  String doctorName;
    private String gender;
    @Size(max= 200,message = "擅长领域最多200个字符")
    private String specialty;
    private String intro;
}
