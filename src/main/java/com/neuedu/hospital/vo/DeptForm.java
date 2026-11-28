package com.neuedu.hospital.vo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 科室新增表单
 */
@Data
public class DeptForm {

    @NotBlank(message = "科室名称不能为空")
    @Size(max = 50, message = "科室名称最多50个字符")
    private String deptName;

    @NotBlank(message = "科室编码不能为空")
    @Size(max = 30, message = "科室编码最多30个字符")
    private String deptCode;

    private String location;

    private Integer sortNo;

}
