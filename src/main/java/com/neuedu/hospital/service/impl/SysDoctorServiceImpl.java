package com.neuedu.hospital.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.neuedu.hospital.common.exception.BusinessException;
import com.neuedu.hospital.entity.SysDept;
import com.neuedu.hospital.entity.SysDoctor;
import com.neuedu.hospital.entity.SysTitle;
import com.neuedu.hospital.mapper.SysDoctorMapper;
import com.neuedu.hospital.service.SysDeptService;
import com.neuedu.hospital.service.SysDoctorService;
import com.neuedu.hospital.service.SysTitleService;
import com.neuedu.hospital.vo.DoctorForm;
import com.neuedu.hospital.vo.DoctorVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SysDoctorServiceImpl extends ServiceImpl<SysDoctorMapper, SysDoctor> implements SysDoctorService {
private  final SysDeptService deptService;
private  final  SysTitleService titleService;
public  SysDoctorServiceImpl(SysDeptService deptService, SysTitleService titleService){
    this.deptService=deptService;
    this.titleService = titleService;
}
@Override
    public Page<DoctorVO> pageDoctor(int pageNo,int pageSize,Long deptId,String doctorName){
    QueryWrapper wrapper = QueryWrapper.create()
            .eq("dept_id",deptId,deptId!=null)
            .like("doctor_name",doctorName,doctorName!=null && !doctorName.isBlank())
            .orderBy("id",true);
    Page<SysDoctor> page = page(Page.of(pageNo,pageSize),wrapper);
    List<SysDoctor> rows = page.getRecords();
    Map<Long,String> deptNames = rows.isEmpty() ? Map.of()
            : deptService.listByIds(rows.stream().map(SysDoctor::getDeptId).distinct().toList())
            .stream().collect(Collectors.toMap(SysDept::getId, SysDept::getDeptName));
    Map<Long,SysTitle> titles = rows.isEmpty() ? Map.of()
            : titleService.listByIds(rows.stream().map(SysDoctor::getTitleId).distinct().toList())
            .stream().collect(Collectors.toMap(SysTitle:: getId,t ->t));
    List<DoctorVO> vos = rows.stream().map(d ->{
        DoctorVO vo =new DoctorVO();
        vo.setId(d.getId());
        vo.setDoctorName(d.getDoctorName());
        vo.setGender(d.getGender());
        vo.setDeptId(d.getDeptId());
        vo.setDeptName(deptNames.get(d.getDeptId()));
        vo.setTitleId(d.getTitleId());
        SysTitle title = titles.get(d.getTitleId());
        if (title !=null){
            vo.setTitleName(title.getTitleName());
            vo.setRegFee(title.getRegFee());
        }
        vo.setSpecialty(d.getSpecialty());
        vo.setEnabled(d.getEnabled());
        return vo;
    }).toList();
    Page<DoctorVO> result=Page.of(page.getPageNumber(),page.getPageSize(),page.getTotalRow());
    result.setRecords(vos);
    return result;
}
@Override
    @Transactional(rollbackFor = Exception.class)
    public void createDoctor(DoctorForm form ){
    if (deptService.getById(form.getDeptId()) == null){
        throw new BusinessException("科室不存在");
    }
    if (titleService.getById(form.getTitleId())==null){
        throw new BusinessException("职称不存在");
    }
    SysDoctor doctor= new SysDoctor();
    doctor.setDeptId(form.getDeptId());
    doctor.setTitleId(form.getTitleId());
    doctor.setDoctorName(form.getDoctorName());
    doctor.setGender(form.getGender());
    doctor.setSpecialty(form.getSpecialty());
    doctor.setIntro(form.getIntro());
    doctor.setEnabled(true);
    save(doctor);
}
}
