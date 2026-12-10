package com.neuedu.hospital.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.row.Db;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.neuedu.hospital.common.ResultCode;
import com.neuedu.hospital.common.exception.BusinessException;
import com.neuedu.hospital.entity.SysDept;
import com.neuedu.hospital.entity.SysDoctor;
import com.neuedu.hospital.entity.SysPatient;
import com.neuedu.hospital.entity.SysRegistration;
import com.neuedu.hospital.entity.SysSchedule;
import com.neuedu.hospital.entity.SysSlot;
import com.neuedu.hospital.entity.SysTitle;
import com.neuedu.hospital.mapper.SysRegistrationMapper;
import com.neuedu.hospital.service.SysDeptService;
import com.neuedu.hospital.service.SysDoctorService;
import com.neuedu.hospital.service.SysPatientService;
import com.neuedu.hospital.service.SysRegistrationService;
import com.neuedu.hospital.service.SysScheduleService;
import com.neuedu.hospital.service.SysSlotService;
import com.neuedu.hospital.service.SysTitleService;
import com.neuedu.hospital.service.SysUserService;
import com.neuedu.hospital.vo.LockVO;
import com.neuedu.hospital.vo.RegistrationForm;
import com.neuedu.hospital.vo.RegistrationVO;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 挂号业务实现。
 *
 * <p>整个模块的核心只有一句话：**用“条件更新”抢号，用“受影响行数”判断成败**。
 * 不使用 select ... for update 悲观锁，也不在 Java 里加 synchronized，
 * 因为前者会长时间占着行锁，后者在多实例部署时完全失效。</p>
 */
@Service
public class SysRegistrationServiceImpl extends ServiceImpl<SysRegistrationMapper, SysRegistration>
        implements SysRegistrationService {

    /** 号源状态：可挂号 */
    private static final int SLOT_AVAILABLE = 0;
    /** 号源状态：锁定中 */
    private static final int SLOT_LOCKED = 1;
    /** 号源状态：已挂号 */
    private static final int SLOT_TAKEN = 2;

    /** 挂号单状态：锁定中 */
    private static final int REG_LOCKED = 0;
    /** 挂号单状态：已挂号 */
    private static final int REG_CONFIRMED = 1;
    /** 挂号单状态：已取消 */
    private static final int REG_CANCELLED = 2;
    /** 挂号单状态：已过期 */
    private static final int REG_EXPIRED = 3;

    /** 排班状态：正常出诊 */
    private static final int SCHEDULE_NORMAL = 1;

    /** 锁号保留时长（分钟）：给用户留出确认时间，超时自动释放 */
    private static final int LOCK_MINUTES = 10;

    private final SysScheduleService scheduleService;
    private final SysSlotService slotService;
    private final SysDoctorService doctorService;
    private final SysDeptService deptService;
    private final SysTitleService titleService;
    private final SysPatientService patientService;
    /** 读当前登录人的角色/医生 id/患者 id，用于数据隔离 */
    private final SysUserService userService;

    public SysRegistrationServiceImpl(SysScheduleService scheduleService,
                                      SysSlotService slotService,
                                      SysDoctorService doctorService,
                                      SysDeptService deptService,
                                      SysTitleService titleService,
                                      SysPatientService patientService,
                                      SysUserService userService) {
        this.scheduleService = scheduleService;
        this.slotService = slotService;
        this.doctorService = doctorService;
        this.deptService = deptService;
        this.titleService = titleService;
        this.patientService = patientService;
        this.userService = userService;
    }

    /**
     * 锁号。
     *
     * <p>事务边界：锁号、扣剩余号数、建患者、写挂号单四步必须一起成功。
     * 任何一步失败都要整体回滚，否则会出现“号被锁了但没有挂号单”的僵尸号。</p>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public LockVO lock(RegistrationForm form) {
        // 1. 排班必须存在且在出诊状态
        SysSchedule schedule = scheduleService.getById(form.getScheduleId());
        if (schedule == null || !Integer.valueOf(SCHEDULE_NORMAL).equals(schedule.getStatus())) {
            throw new BusinessException("该排班不存在或已停诊");
        }
        // 2. 不允许挂过去的号（数据库层面没有这个约束，只能应用层判断）
        if (schedule.getWorkDate().isBefore(LocalDate.now())) {
            throw new BusinessException("不能挂已经过去的号");
        }
        // 3. 医生必须存在且处于启用状态。
        //    医生停用后，历史排班仍然在，只校验排班状态的话，
        //    停用的医生还能继续被挂号。这里在锁号入口统一拦住。

        SysDoctor doctor = doctorService.getById(schedule.getDoctorId());
        if (doctor==null||!Boolean.TRUE.equals(doctor.getEnabled())){
            throw new BusinessException("该医生已停用，无法挂号");
        }

        // 4. 找该排班下号序最小的可挂号源
        SysSlot candidate = slotService.getOne(QueryWrapper.create()
                .eq("schedule_id", schedule.getId())
                .eq("status", SLOT_AVAILABLE)
                .orderBy("seq_no", true));
        if (candidate == null) {
            throw new BusinessException("该时段号源已挂完");
        }

        // 5. 关键一步：条件更新抢号。
        //    "where id = ? and status = 0" 保证只有“此刻仍然是可挂”才算成功；
        //    返回 0 行说明刚被别的请求抢走，直接让用户重试，不做重试循环（避免雪崩）。
        LocalDateTime expireAt = LocalDateTime.now().plusMinutes(LOCK_MINUTES);
        int locked = Db.updateBySql(
                "update sys_slot set status = ?, lock_expire = ? where id = ? and status = ?",
                SLOT_LOCKED, expireAt, candidate.getId(), SLOT_AVAILABLE);
        if (locked == 0) {
            throw new BusinessException("该号刚被他人抢走，请重新挂号");
        }

        // 6. 扣剩余号数。条件 "remain > 0" 是第二道保险：
        //    即使号源状态和 remain 因为历史数据不一致，也不会把 remain 扣成负数。
        int remainUpdated = Db.updateBySql(
                "update sys_schedule set remain = remain - 1 where id = ? and remain > 0",
                schedule.getId());
        if (remainUpdated == 0) {
            throw new BusinessException("该时段号源已挂完");
        }

        // 7. 患者：按身份证查，没有就建档
        SysPatient patient = patientService.findOrCreate(form.getPatientName(), form.getIdCard(), form.getPhone());

        // 7.1 患者账号的数据归属：
        //     首次挂号时把“本次建档的患者”绑定到账号上，之后只允许给自己挂号。
        //     绑定和挂号在同一个事务里，失败会一起回滚。
        if ("PATIENT".equals(userService.getCurrentRole())) {
            Long boundPatientId = userService.getCurrentPatientId();
            if (boundPatientId == null) {
                userService.bindCurrentPatient(patient.getId());
            } else if (!boundPatientId.equals(patient.getId())) {
                throw new BusinessException("患者账号只能给自己挂号");
            }
        }

        // 8. 挂号费取“医生 -> 职称 -> regFee”，并在下单时快照进挂号单
        SysTitle title = titleService.getById(doctor.getTitleId());

        SysRegistration registration = new SysRegistration();
        registration.setPatientId(patient.getId());
        registration.setScheduleId(schedule.getId());
        registration.setSlotId(candidate.getId());
        registration.setDoctorId(schedule.getDoctorId());
        registration.setDeptId(doctor.getDeptId());
        registration.setRegFee(title == null ? null : title.getRegFee());
        registration.setStatus(REG_LOCKED);
        registration.setCreateTime(LocalDateTime.now());
        registration.setUpdateTime(LocalDateTime.now());
        save(registration);

        LockVO vo = new LockVO();
        vo.setRegistrationId(registration.getId());
        vo.setSlotId(candidate.getId());
        vo.setSeqNo(candidate.getSeqNo());
        vo.setExpireAt(expireAt);
        return vo;
    }

    /**
     * 确认挂号：锁定的号 -> 正式挂出。
     *
     * <p>两次条件更新分别守住“号源还是锁定的”和“挂号单还是待确认的”，
     * 所以重复点击确认、或者确认一个已超时的号，都不会产生脏数据。</p>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirm(Long registrationId) {
        SysRegistration registration = getById(registrationId);
        if (registration == null) {
            throw new BusinessException("挂号单不存在");
        }
        // 医生/患者只能操作自己名下的单子
        checkDataScope(registration);
        if (!Integer.valueOf(REG_LOCKED).equals(registration.getStatus())) {
            throw new BusinessException("该挂号单不是待确认状态");
        }

        SysSlot slot = slotService.getById(registration.getSlotId());
        if (slot == null || !Integer.valueOf(SLOT_LOCKED).equals(slot.getStatus())) {
            throw new BusinessException("号源锁定已失效，请重新挂号");
        }
        if (slot.getLockExpire() != null && slot.getLockExpire().isBefore(LocalDateTime.now())) {
            throw new BusinessException("锁定已超时，请重新挂号");
        }

        // 条件更新：只有“仍然锁定”才改为“已挂号”，否则说明已被释放或已被别人确认
        int slotUpdated = Db.updateBySql(
                "update sys_slot set status = ?, lock_expire = null where id = ? and status = ?",
                SLOT_TAKEN, slot.getId(), SLOT_LOCKED);
        if (slotUpdated == 0) {
            throw new BusinessException("号源锁定已失效，请重新挂号");
        }

        // 挂号单同样用条件更新，防止同一条单被并发确认两次
        int regUpdated = Db.updateBySql(
                "update sys_registration set status = ?, update_time = now() where id = ? and status = ?",
                REG_CONFIRMED, registrationId, REG_LOCKED);
        if (regUpdated == 0) {
            throw new BusinessException("挂号单状态已变更，请刷新后重试");
        }
    }

    /**
     * 取消挂号：把号放回可挂状态，并把剩余号数加回来。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long registrationId) {
        SysRegistration registration = getById(registrationId);
        if (registration == null) {
            throw new BusinessException("挂号单不存在");
        }
        // 医生/患者只能取消自己名下的单子
        checkDataScope(registration);
        if (Integer.valueOf(REG_CANCELLED).equals(registration.getStatus())) {
            throw new BusinessException("该挂号单已取消，请勿重复操作");
        }
        release(registration, REG_CANCELLED);
    }

    /**
     * 定时释放超时锁。每 60 秒跑一次。
     *
     * <p>为什么需要它：用户锁号后如果一直不确认，号会永久处于“锁定中”，
     * 既不能挂也不能退。定时任务负责把这些号捞回来。</p>
     *
     * @return 本次释放的号源数量
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @Scheduled(fixedDelay = 60_000)
    public int releaseExpired() {
        LocalDateTime now = LocalDateTime.now();
        List<SysSlot> expired = slotService.list(QueryWrapper.create()
                .eq("status", SLOT_LOCKED)
                .lt("lock_expire", now));
        if (expired.isEmpty()) {
            return 0;
        }

        int released = 0;
        for (SysSlot slot : expired) {
            // 再次带上状态和过期时间做条件更新：扫描到执行之间，用户可能刚好确认了
            int rows = Db.updateBySql(
                    "update sys_slot set status = ?, lock_expire = null where id = ? and status = ? and lock_expire < ?",
                    SLOT_AVAILABLE, slot.getId(), SLOT_LOCKED, now);
            if (rows == 0) {
                continue;
            }
            // 把对应的锁定中挂号单标记为已过期
            Db.updateBySql(
                    "update sys_registration set status = ?, update_time = now() where slot_id = ? and status = ?",
                    REG_EXPIRED, slot.getId(), REG_LOCKED);
            // 号还回来了，剩余号数加 1
            Db.updateBySql("update sys_schedule set remain = remain + 1 where id = ?", slot.getScheduleId());
            released++;
        }
        return released;
    }

    /**
     * 分页查询挂号记录。
     *
     * @param pageNo   页码
     * @param pageSize 每页条数
     * @param status   状态过滤，null 表示全部
     */
    @Override
    public Page<RegistrationVO> pageRegistration(int pageNo, int pageSize, Integer status) {
        // 数据隔离：
        // 医生只能看自己名下的挂号单；患者只能看自己的挂号单；管理员看全部。
        QueryWrapper wrapper = QueryWrapper.create()
                .eq("status", status, status != null)
                .orderBy("id", false);
        String role = userService.getCurrentRole();
        if ("DOCTOR".equals(role)) {
            Long doctorId = userService.getCurrentDoctorId();
            if (doctorId == null) {
                return emptyRegistrationPage(pageNo, pageSize);
            }
            wrapper.eq("doctor_id", doctorId);
        } else if ("PATIENT".equals(role)) {
            Long patientId = userService.getCurrentPatientId();
            if (patientId == null) {
                // 还没挂过号、没绑定患者档案，自然没有挂号记录
                return emptyRegistrationPage(pageNo, pageSize);
            }
            wrapper.eq("patient_id", patientId);
        }

        Page<SysRegistration> page = page(Page.of(pageNo, pageSize), wrapper);

        List<SysRegistration> rows = page.getRecords();
        if (rows.isEmpty()) {
            Page<RegistrationVO> empty = Page.of(page.getPageNumber(), page.getPageSize(), page.getTotalRow());
            empty.setRecords(List.of());
            return empty;
        }

        // 批量把外键翻译成名称，避免在循环里逐条查库（N+1）
        Map<Long, SysPatient> patients = patientService.listByIds(
                        rows.stream().map(SysRegistration::getPatientId).distinct().toList())
                .stream().collect(Collectors.toMap(SysPatient::getId, p -> p));
        Map<Long, SysDoctor> doctors = doctorService.listByIds(
                        rows.stream().map(SysRegistration::getDoctorId).distinct().toList())
                .stream().collect(Collectors.toMap(SysDoctor::getId, d -> d));
        Map<Long, SysDept> depts = deptService.listByIds(
                        rows.stream().map(SysRegistration::getDeptId).distinct().toList())
                .stream().collect(Collectors.toMap(SysDept::getId, d -> d));
        Map<Long, SysSchedule> schedules = scheduleService.listByIds(
                        rows.stream().map(SysRegistration::getScheduleId).distinct().toList())
                .stream().collect(Collectors.toMap(SysSchedule::getId, s -> s));
        Map<Long, SysSlot> slots = slotService.listByIds(
                        rows.stream().map(SysRegistration::getSlotId).distinct().toList())
                .stream().collect(Collectors.toMap(SysSlot::getId, s -> s));

        List<RegistrationVO> vos = rows.stream().map(r -> {
            RegistrationVO vo = new RegistrationVO();
            vo.setId(r.getId());
            SysPatient patient = patients.get(r.getPatientId());
            if (patient != null) {
                vo.setPatientName(patient.getName());
                vo.setIdCard(patient.getIdCard());
            }
            SysDoctor doctor = doctors.get(r.getDoctorId());
            if (doctor != null) {
                vo.setDoctorName(doctor.getDoctorName());
            }
            SysDept dept = depts.get(r.getDeptId());
            if (dept != null) {
                vo.setDeptName(dept.getDeptName());
            }
            SysSchedule schedule = schedules.get(r.getScheduleId());
            if (schedule != null) {
                vo.setWorkDate(schedule.getWorkDate());
                vo.setPeriod(schedule.getPeriod());
                vo.setPeriodText(Integer.valueOf(1).equals(schedule.getPeriod()) ? "上午" : "下午");
            }
            SysSlot slot = slots.get(r.getSlotId());
            if (slot != null) {
                vo.setSeqNo(slot.getSeqNo());
            }
            vo.setRegFee(r.getRegFee());
            vo.setStatus(r.getStatus());
            vo.setStatusText(statusText(r.getStatus()));
            vo.setCreateTime(r.getCreateTime());
            return vo;
        }).toList();

        Page<RegistrationVO> result = Page.of(page.getPageNumber(), page.getPageSize(), page.getTotalRow());
        result.setRecords(vos);
        return result;
    }

    /**
     * 查询单条挂号详情。
     *
     * <p>返回的 VO 和分页接口是同一个，前端不用写两套渲染逻辑。
     * 单条详情按主键查 5 次关联表就够了，不需要像分页那样做批量翻译。</p>
     */

    @Override
    public RegistrationVO getRegistration(Long registrationId) {
        // 逻辑删除的挂号单会被 getById 自动过滤（查不到），统一按“不存在”处理
        SysRegistration registration = getById(registrationId);
        if (registration == null){
            throw  new BusinessException("挂号单不存在");
        }
        // 医生/患者只能查看自己名下的单子
        checkDataScope(registration);
        RegistrationVO vo = new RegistrationVO();
        vo.setId(registration.getId());
        // 挂号费是下单时的快照，直接读挂号单，不要再去职称表取当前值
        vo.setRegFee(registration.getRegFee());
        vo.setStatus(registration.getStatus());
        vo.setStatusText(statusText(registration.getStatus()));
        vo.setCreateTime(registration.getCreateTime());
        //患者
        SysPatient patient = patientService.getById(registration.getPatientId());
        if (patient !=null){
            vo.setPatientName(patient.getName());
            vo.setIdCard(patient.getIdCard());
        }
        //医生
        SysDoctor doctor = doctorService.getById(registration.getDoctorId());
        if (doctor !=null){
            vo.setDoctorName(doctor.getDoctorName());
        }
        //科室
        SysDept dept = deptService.getById(registration.getDeptId());
        if (dept!=null){
            vo.setDeptName(dept.getDeptName());
        }
        //排班：日期，时段
        SysSchedule schedule = scheduleService.getById(registration.getScheduleId());
        if (schedule != null){
            vo.setWorkDate(schedule.getWorkDate());
            vo.setPeriod(schedule.getPeriod());
            vo.setPeriodText(Integer.valueOf(1).equals(schedule.getPeriod())?"上午":"下午");
        }
        //号源：号序
        SysSlot slot = slotService.getById(registration.getSlotId());
        if (slot!=null){
            vo.setSeqNo(slot.getSeqNo());
        }
        return vo;
    }

    /**
     * 释放号源并终结挂号单的公共逻辑，取消和超时释放复用同一段。
     *
     * <p>顺序：先放号（条件更新，只有仍处于锁定/已挂状态才释放），
     * 释放成功后才把 remain 加回来，最后更新挂号单状态。
     * 这样重复调用（比如用户连点两次取消）也不会把 remain 加多。</p>
     */
    private void release(SysRegistration registration, int newStatus) {
        int slotUpdated = Db.updateBySql(
                "update sys_slot set status = ?, lock_expire = null where id = ? and status in (?, ?)",
                SLOT_AVAILABLE, registration.getSlotId(), SLOT_LOCKED, SLOT_TAKEN);
        if (slotUpdated > 0) {
            Db.updateBySql("update sys_schedule set remain = remain + 1 where id = ?", registration.getScheduleId());
        }
        Db.updateBySql(
                "update sys_registration set status = ?, update_time = now() where id = ? and status in (?, ?)",
                newStatus, registration.getId(), REG_LOCKED, REG_CONFIRMED);
    }

    /**
     * 数据隔离校验：管理员不限制；医生只能访问自己 doctor_id 的单子；
     * 患者只能访问自己 patient_id 的单子。越权统一返回 code=403。
     */
    private void checkDataScope(SysRegistration registration) {
        String role = userService.getCurrentRole();
        if ("DOCTOR".equals(role)) {
            Long doctorId = userService.getCurrentDoctorId();
            if (doctorId == null || !doctorId.equals(registration.getDoctorId())) {
                throw new BusinessException(ResultCode.FORBIDDEN);
            }
        } else if ("PATIENT".equals(role)) {
            Long patientId = userService.getCurrentPatientId();
            if (patientId == null || !patientId.equals(registration.getPatientId())) {
                throw new BusinessException(ResultCode.FORBIDDEN);
            }
        }
    }

    /** 当前账号没有可见数据时返回空页，保持和正常分页相同的结构 */
    private Page<RegistrationVO> emptyRegistrationPage(int pageNo, int pageSize) {
        Page<RegistrationVO> empty = Page.of(pageNo, pageSize, 0);
        empty.setRecords(List.of());
        return empty;
    }

    /** 状态值转中文，集中在一处，避免前端各自翻译导致文案不一致 */
    private String statusText(Integer status) {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case REG_LOCKED -> "待确认";
            case REG_CONFIRMED -> "已挂号";
            case REG_CANCELLED -> "已取消";
            case REG_EXPIRED -> "已过期";
            default -> "未知";
        };
    }

}
