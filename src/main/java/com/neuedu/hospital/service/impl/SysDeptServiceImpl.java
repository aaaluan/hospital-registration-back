package com.neuedu.hospital.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.neuedu.hospital.common.exception.BusinessException;
import com.neuedu.hospital.entity.SysDept;
import com.neuedu.hospital.mapper.SysDeptMapper;
import com.neuedu.hospital.service.SysDeptService;
import com.neuedu.hospital.vo.DeptForm;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 科室业务实现
 */
@Service
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDept> implements SysDeptService {

    @Override
    public Page<SysDept> pageDept(int pageNo, int pageSize, String deptName) {
        QueryWrapper wrapper = QueryWrapper.create().orderBy("sort_no", true);
        if (StringUtils.hasText(deptName)) {
            wrapper.like("dept_name", deptName);
        }
        return page(Page.of(pageNo, pageSize), wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createDept(DeptForm form) {
        long exists = count(QueryWrapper.create().eq("dept_code", form.getDeptCode()));
        if (exists > 0) {
            throw new BusinessException("科室编码已存在");
        }

        SysDept dept = new SysDept();
        dept.setDeptName(form.getDeptName());
        dept.setDeptCode(form.getDeptCode());
        dept.setLocation(form.getLocation());
        dept.setEnabled(true);
        dept.setSortNo(form.getSortNo() == null ? 999 : form.getSortNo());
        dept.setCreateTime(LocalDateTime.now());
        dept.setUpdateTime(LocalDateTime.now());
        save(dept);
    }

}
