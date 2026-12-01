package com.neuedu.hospital.vo;

import lombok.Data;

import java.math.BigDecimal;
@Data
public class DoctorVO {
    private  Long id;
    private  String doctorName;
    private String gender;
    private  Long deptId;
    private  String deptName;
    private  Long titleId;
    private  String titleName;
    private BigDecimal regFee;
    private  String specialty;
    private  Boolean enabled;
}
