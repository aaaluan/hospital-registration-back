package com.neuedu.hospital.service.impl;

import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.neuedu.hospital.entity.SysPatient;
import com.neuedu.hospital.mapper.SysPatientMapper;
import com.neuedu.hospital.service.SysPatientService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 患者业务实现。
 */
@Service
public class SysPatientServiceImpl extends ServiceImpl<SysPatientMapper, SysPatient> implements SysPatientService {

    /**
     * 按身份证查患者，没有就建档。
     *
     * <p>为什么不是“先查再插”这么简单？并发下两个请求可能同时查不到、同时插入，
     * 于是同一身份证出现两条记录。这里靠 uk_patient_id_card 唯一索引兜底：
     * 插入撞唯一键时说明别人刚建好，改为把那条查出来返回，而不是报错给用户。</p>
     */
    @Override
    public SysPatient findOrCreate(String name, String idCard, String phone) {
        SysPatient exists = getOne(QueryWrapper.create().eq("id_card", idCard));
        if (exists != null) {
            return exists;
        }

        SysPatient patient = new SysPatient();
        patient.setName(name);
        patient.setIdCard(idCard);
        patient.setPhone(phone);
        patient.setCreateTime(LocalDateTime.now());
        patient.setUpdateTime(LocalDateTime.now());
        try {
            save(patient);
            return patient;
        } catch (DuplicateKeyException e) {
            // 并发下别人先插入了同一身份证，直接复用那条记录
            return getOne(QueryWrapper.create().eq("id_card", idCard));
        }
    }

}
