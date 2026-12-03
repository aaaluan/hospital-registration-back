package com.neuedu.hospital.service;

import com.mybatisflex.core.service.IService;
import com.neuedu.hospital.entity.SysPatient;

/**
 * 患者业务接口。
 *
 * <p>患者信息目前只服务于挂号，没有独立的增删改查页面，
 * 所以这里只暴露挂号需要的一个方法，等以后做患者管理再扩展。</p>
 */
public interface SysPatientService extends IService<SysPatient> {

    /**
     * 按身份证查找患者，不存在则新建。
     *
     * @param name   姓名
     * @param idCard 身份证号（业务唯一键）
     * @param phone  手机号
     * @return 已存在的或新建的患者
     */
    SysPatient findOrCreate(String name, String idCard, String phone);

}
