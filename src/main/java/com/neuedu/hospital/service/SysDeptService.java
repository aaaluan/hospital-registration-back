package com.neuedu.hospital.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.service.IService;
import com.neuedu.hospital.entity.SysDept;
import com.neuedu.hospital.vo.DeptForm;

import java.util.List;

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

    /**
     * 修改科室
     */

    void updateDept(Long id,DeptForm form );

    /**
     * 逻辑删除科室
     * 如果该科室下还有未删除的医生，不允许删除该科室
     */
    void deleteDept(Long id);

    /**
     * 启用停用科室
     */
void changeEnabled(Long id,Boolean enabled);
    /**
     * 科室下拉列表（只返回启用中的科室，前端下拉框用）。
     *
     * <p>这是典型的"读多写少"数据，适合加缓存。</p>
     */
    List<SysDept> listDept();


}
