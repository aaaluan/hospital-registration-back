package com.neuedu.hospital.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.service.IService;
import com.neuedu.hospital.entity.SysSchedule;
import com.neuedu.hospital.vo.ScheduleForm;
import com.neuedu.hospital.vo.ScheduleVO;
import com.neuedu.hospital.vo.SlotVO;

import java.time.LocalDate;
import java.util.List;

/**
 * 排班与号源业务接口。
 *
 * <p>排班和号源是强绑定的两个表，所以统一放在这一个 Service 里对外提供能力：
 * 建排班时顺带生成号源、停诊时处理排班状态、查看排班时列出号源。</p>
 */
public interface SysScheduleService extends IService<SysSchedule> {

    /**
     * 新增排班，并为该排班生成 total 条号源。
     *
     * @param form 排班表单（医生、日期、时段、号源总数）
     */
    void createSchedule(ScheduleForm form);

    /**
     * 分页查询排班，并把 doctorId / period 翻译成医生姓名、科室名、上下午文案。
     *
     * @param pageNo     页码，从 1 开始
     * @param pageSize   每页条数
     * @param doctorId   按医生过滤，可为 null 表示不过滤
     * @param date       按出诊日期过滤，可为 null 表示不过滤
     * @return 分页结果，records 为 ScheduleVO
     */
    Page<ScheduleVO> pageSchedule(int pageNo, int pageSize, Long doctorId, LocalDate date);

    /**
     * 查询某个排班下的全部号源。
     *
     * @param scheduleId 排班 id
     * @return 号源列表，按号序升序；只包含 id、seqNo、status 三个对外字段
     */
    List<SlotVO> listSlots(Long scheduleId);

    /**
     * 停诊：把排班状态置为 0。
     *
     * @param scheduleId 排班 id
     */
    void stopSchedule(Long scheduleId);

    /**
     * 查询单条排班详情，用于前端“编辑”时回显。
     *
     * @param scheduleId 排班 id
     * @return 排班详情（含医生姓名、科室名、上下午文案）
     */
    ScheduleVO getSchedule(Long scheduleId);


    /**
     * 修改排班：日期、时段、总号数可以改，医生不允许改。
     *
     * <p>只有当前没有任何号被占用时才允许修改，改完会同步增删号源。</p>
     *
     * @param scheduleId 排班 id
     * @param form       排班表单
     */

    void updateSchedule(Long scheduleId,ScheduleForm form);

    /**
     * 恢复出诊：把已停诊（status=0）的排班改回正常出诊（status=1）。
     *
     * @param scheduleId 排班 id
     */

    void resumeSchedule(Long scheduleId);




}
