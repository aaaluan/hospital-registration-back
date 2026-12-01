package com.neuedu.hospital.controller;

import com.mybatisflex.core.paginate.Page;
import com.neuedu.hospital.common.Result;
import com.neuedu.hospital.service.SysDoctorService;
import com.neuedu.hospital.vo.DoctorForm;
import com.neuedu.hospital.vo.DoctorVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/doctor")
public class SysDoctorController {
    private SysDoctorService sysDoctorService;
    public  SysDoctorController (SysDoctorService sysDoctorService){
        this.sysDoctorService= sysDoctorService;
    }
    @GetMapping("/page")
    public Result<Page<DoctorVO>> page(Integer pageNo,Integer pageSize,Long deptId,String doctorName){
        int no = (pageNo == null || pageNo < 1) ? 1 : pageNo;
        int size = (pageSize == null || pageSize < 1 || pageSize > 100) ? 10 : pageSize;
        return Result.success(sysDoctorService.pageDoctor(no,size,deptId,doctorName));
    }
    @PostMapping
    public Result<Void> add(@Valid @RequestBody DoctorForm form){
        sysDoctorService.createDoctor(form);
        return Result.success();
    }
}
