package com.neuedu.hospital.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.service.IService;
import com.neuedu.hospital.entity.SysDept;
import com.neuedu.hospital.vo.DeptForm;

/**
 * 科室业务接口
 */
public interface SysDeptService extends IService<SysDept> {

    /**
     * 分页查询科室
     */
    Page<SysDept> pageDept(int pageNo, int pageSize, String deptName);

    /**
     * 新增科室
     */
    void createDept(DeptForm form);

}
