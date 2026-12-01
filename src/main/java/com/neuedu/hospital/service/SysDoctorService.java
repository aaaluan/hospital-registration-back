package com.neuedu.hospital.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.service.IService;
import com.neuedu.hospital.entity.SysDoctor;
import com.neuedu.hospital.vo.DoctorForm;
import com.neuedu.hospital.vo.DoctorVO;

public interface SysDoctorService extends IService<SysDoctor> {
    Page<DoctorVO> pageDoctor(int pageNo,int pageSize,Long deptId,String doctorName);
    void createDoctor(DoctorForm form);
}
