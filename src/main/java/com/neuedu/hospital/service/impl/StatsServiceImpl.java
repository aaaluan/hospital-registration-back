package com.neuedu.hospital.service.impl;

import com.mybatisflex.core.query.QueryWrapper;
import com.neuedu.hospital.service.StatsService;
import com.neuedu.hospital.service.SysDeptService;
import com.neuedu.hospital.service.SysDoctorService;
import com.neuedu.hospital.service.SysRegistrationService;
import com.neuedu.hospital.service.SysScheduleService;
import com.neuedu.hospital.service.SysUserService;
import com.neuedu.hospital.vo.StatsVO;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 首页数据看板实现。
 *
 * <p>统计口径统一放在这里，避免前端各页面自己算一遍导致数字对不上。
 * 数据隔离复用 SysUserService 提供的当前登录人信息。</p>
 */
@Service
public class StatsServiceImpl implements StatsService {

    private final SysDeptService deptService;
    private final SysDoctorService doctorService;
    private final SysScheduleService scheduleService;
    private final SysRegistrationService registrationService;
    private final SysUserService userService;

    public StatsServiceImpl(SysDeptService deptService,
                            SysDoctorService doctorService,
                            SysScheduleService scheduleService,
                            SysRegistrationService registrationService,
                            SysUserService userService) {
        this.deptService = deptService;
        this.doctorService = doctorService;
        this.scheduleService = scheduleService;
        this.registrationService = registrationService;
        this.userService = userService;
    }

    @Override
    public StatsVO summary() {
        StatsVO vo = new StatsVO();

        // 科室、医生是全院共享的基础数据，三种角色都展示总数
        vo.setDeptCount(deptService.count(QueryWrapper.create().eq("enabled", true)));
        vo.setDoctorCount(doctorService.count(QueryWrapper.create().eq("enabled", true)));

        // 角色范围：医生只统计自己的，患者只统计自己的，管理员不限制
        String role = userService.getCurrentRole();
        Long doctorId = "DOCTOR".equals(role) ? userService.getCurrentDoctorId() : null;
        Long patientId = "PATIENT".equals(role) ? userService.getCurrentPatientId() : null;

        // 今日出诊排班：医生看自己的；患者看全院（用于了解今天能挂哪些号）
        QueryWrapper scheduleWrapper = QueryWrapper.create()
                .eq("work_date", LocalDate.now())
                .eq("status", 1)
                .eq("doctor_id", doctorId, doctorId != null);
        vo.setScheduleTodayCount(scheduleService.count(scheduleWrapper));

        LocalDateTime todayStart = LocalDate.now().atStartOfDay();

        // 今日新增挂号
        QueryWrapper todayWrapper = QueryWrapper.create().ge("create_time", todayStart);
        if (doctorId != null) {
            todayWrapper.eq("doctor_id", doctorId);
        }
        if (patientId != null) {
            todayWrapper.eq("patient_id", patientId);
        }
        vo.setRegistrationTodayCount(registrationService.count(todayWrapper));

        // 待确认挂号单
        QueryWrapper pendingWrapper = QueryWrapper.create().eq("status", 0);
        if (doctorId != null) {
            pendingWrapper.eq("doctor_id", doctorId);
        }
        if (patientId != null) {
            pendingWrapper.eq("patient_id", patientId);
        }
        vo.setPendingCount(registrationService.count(pendingWrapper));

        // 历史挂号总数
        QueryWrapper totalWrapper = QueryWrapper.create();
        if (doctorId != null) {
            totalWrapper.eq("doctor_id", doctorId);
        }
        if (patientId != null) {
            totalWrapper.eq("patient_id", patientId);
        }
        vo.setTotalRegistrationCount(registrationService.count(totalWrapper));

        return vo;
    }
}
