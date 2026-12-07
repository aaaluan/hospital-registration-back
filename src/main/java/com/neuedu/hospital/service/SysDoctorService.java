package com.neuedu.hospital.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.service.IService;
import com.neuedu.hospital.entity.SysDoctor;
import com.neuedu.hospital.vo.DoctorForm;
import com.neuedu.hospital.vo.DoctorVO;

/**
 * 医生业务接口。
 *
 * <p>继承 IService 获得通用的保存、按 id 查询等能力，
 * 本接口只声明医生特有的两个业务动作。</p>
 */
public interface SysDoctorService extends IService<SysDoctor> {

    /**
     * 分页查询医生列表（含科室名、职称名、挂号费）。
     *
     * @param pageNo     页码，从 1 开始
     * @param pageSize   每页条数
     * @param deptId     科室过滤，null 表示不过滤
     * @param doctorName 姓名模糊匹配，null 或空串表示不过滤
     * @return 分页结果，records 为 DoctorVO
     */
    Page<DoctorVO> pageDoctor(int pageNo, int pageSize, Long deptId, String doctorName);

    /**
     * 新增医生。
     *
     * @param form 医生表单
     */
    void createDoctor(DoctorForm form);

    /**
     * 修改医生信息（不含启停）
     *
     */
    void updateDoctor(Long id,DoctorForm form );

    /**
     * 逻辑删除医生，有排班或挂号记录时拒绝
     */

    void deleteDoctor(Long id);

    /**
     * 启用/停用医生
     */
    void changeEnabled(Long id,Boolean enabled);

}
