package com.neuedu.hospital.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.neuedu.hospital.common.exception.BusinessException;
import com.neuedu.hospital.entity.SysDept;
import com.neuedu.hospital.entity.SysDoctor;
import com.neuedu.hospital.entity.SysSchedule;
import com.neuedu.hospital.entity.SysSlot;
import com.neuedu.hospital.mapper.SysScheduleMapper;
import com.neuedu.hospital.service.SysDeptService;
import com.neuedu.hospital.service.SysDoctorService;
import com.neuedu.hospital.service.SysScheduleService;
import com.neuedu.hospital.service.SysSlotService;
import com.neuedu.hospital.service.SysUserService;
import com.neuedu.hospital.vo.ScheduleForm;
import com.neuedu.hospital.vo.ScheduleVO;
import com.neuedu.hospital.vo.SlotVO;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 排班与号源业务实现。
 *
 * <p>本类负责五件事：
 * 1）建排班时校验医生、校验“医生+日期+时段”不重复，并批量生成号源；
 * 2）分页查排班，并把外键翻译成医生姓名、科室名、上下午文案；
 * 3）查单条排班详情；
 * 4）修改排班并同步号源；
 * 5）停诊 / 恢复出诊。</p>
 *
 * <p>设计说明：排班与号源的两张表都在同一个 Service 里操作，
 * 因为“生成号源”属于建排班的一部分，拆成两个独立服务反而容易漏事务。</p>
 */

@Service
public class SysScheduleServiceImpl extends ServiceImpl<SysScheduleMapper, SysSchedule> implements SysScheduleService {

    private final SysDoctorService doctorService;
    private final SysDeptService deptService;
    private final SysSlotService slotService;
    /** 读当前登录人的角色/医生 id，用于“医生只能看自己排班”的数据隔离 */
    private final SysUserService userService;

    /**
     * 构造器注入：三个依赖都是 Spring 管理的 Bean。
     * 用构造器注入而不是 @Autowired 字段注入，好处是依赖不可变（final）、便于单元测试。
     */
    public SysScheduleServiceImpl(SysDoctorService doctorService,
                                  SysDeptService deptService,
                                  SysSlotService slotService,
                                  SysUserService userService) {
        this.doctorService = doctorService;
        this.deptService = deptService;
        this.slotService = slotService;
        this.userService = userService;
    }

    /**
     * 新增排班并生成号源。
     *
     * <p>事务边界说明：这里既有“插排班”又有“批量插号源”，两步必须同成功同失败，
     * 所以用 @Transactional(rollbackFor = Exception.class) 把整个方法括起来。
     * 注意 rollbackFor 要写 Exception.class，否则受检异常不会触发回滚（Spring 默认只回滚 RuntimeException）。</p>
     *
     * @param form 排班表单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createSchedule(ScheduleForm form) {
        // 先校验医生存在，避免插入一条指向不存在医生的排班（数据库没有外键约束兜底）
        if (form.getDoctorId() == null || doctorService.getById(form.getDoctorId()) == null) {
            throw new BusinessException("医生不存在");
        }

        // 唯一性校验：同一个医生、同一天、同一时段只能排一次班。
        // 库里 uk_schedule 唯一索引是最终保障，这里的 count 只是为了给用户返回友好提示。
        long exists = count(QueryWrapper.create()
                .eq("doctor_id", form.getDoctorId())
                .eq("work_date", form.getWorkDate())
                .eq("period", form.getPeriod())
        );
        if (exists > 0) {
            throw new BusinessException("该医生当天该时段已排班");
        }

        SysSchedule schedule = new SysSchedule();
        schedule.setDoctorId(form.getDoctorId());
        schedule.setWorkDate(form.getWorkDate());
        schedule.setPeriod(form.getPeriod());
        schedule.setTotal(form.getTotal());
        // 新建排班时“剩余号数 = 总号数”，之后每挂一个号 remain 减 1
        schedule.setRemain(form.getTotal());
        // 1 = 正常出诊
        schedule.setStatus(1);
        // save 之后 MyBatis-Flex 会把数据库生成的自增主键回填到 schedule.id
        // 并发兜底：两个请求可能同时通过上面的 count 检查（check-then-act 竞态），
        // 最终由数据库的部分唯一索引 uk_schedule 拦住第二个。
        // 这里把 DuplicateKeyException 转成业务异常，否则用户会看到 500。
        try {
            save(schedule);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("该医生当天该时段已排班");
        }

        // 生成号源：total=30 就生成 seq_no 1~30 共 30 条记录
        List<SysSlot> slots = new ArrayList<>();
        for (int i = 1; i <= form.getTotal(); i++) {
            SysSlot slot = new SysSlot();
            // 这一步依赖上面 save 回填的 id，所以顺序不能颠倒
            slot.setScheduleId(schedule.getId());
            slot.setSeqNo(i);
            // 0 = 可挂号
            slot.setStatus(0);
            slots.add(slot);
        }
        // 批量插入，避免循环里逐条 insert 造成 total 次数据库往返
        slotService.saveBatch(slots);
    }

    /**
     * 分页查询排班，并组装展示对象。
     *
     * <p>为什么不直接返回 SysSchedule？因为前端要显示医生姓名、科室名和“上午/下午”，
     * 这些信息不在 sys_schedule 表里，需要在 Service 层翻译好再交给前端。</p>
     *
     * @param pageNo   页码
     * @param pageSize 每页条数
     * @param doctorId 医生过滤条件，null 表示不过滤
     * @param date     日期过滤条件，null 表示不过滤
     * @return 分页结果（records 为 ScheduleVO）
     */
    @Override
    public Page<ScheduleVO> pageSchedule(int pageNo, int pageSize, Long doctorId, LocalDate date) {
        // 数据隔离：医生角色只能看自己的排班。
        // 这里强制覆盖前端传的 doctorId（而不是追加条件），防止医生传别人的 id 越权查询。
        if ("DOCTOR".equals(userService.getCurrentRole())) {
            Long ownDoctorId = userService.getCurrentDoctorId();
            if (ownDoctorId == null) {
                // 账号没绑定医生：返回空页，而不是放行看到全院排班
                Page<ScheduleVO> empty = Page.of(pageNo, pageSize, 0);
                empty.setRecords(List.of());
                return empty;
            }
            doctorId = ownDoctorId;
        }

        // 条件构造：第三个参数是“是否拼接该条件”，传 false 时这段 where 会被整体省略，
        // 这样就不用在 Java 里写一堆 if 来拼 SQL。
        QueryWrapper wrapper = QueryWrapper.create()
                .eq("doctor_id", doctorId, doctorId != null)
                .eq("work_date", date, date != null)
                .orderBy("work_date", true)
                .orderBy("period", true)
                // 追加 id 兜底，保证同日期同时段多条记录时翻页顺序稳定
                .orderBy("id", true);

        Page<SysSchedule> page = page(Page.of(pageNo, pageSize), wrapper);
        List<SysSchedule> rows = page.getRecords();

        // 一次性按 id 批量查医生，避免在循环里逐条查库（N+1 查询问题）
        Map<Long, SysDoctor> doctors = rows.isEmpty() ? Map.of()
                : doctorService.listByIds(rows.stream().map(SysSchedule::getDoctorId).distinct().toList())
                .stream().collect(Collectors.toMap(SysDoctor::getId, d -> d));

        // 再按医生所属科室批量查科室名，同样只查一次
        Map<Long, String> deptNames = doctors.isEmpty() ? Map.of()
                : deptService.listByIds(doctors.values().stream().map(SysDoctor::getDeptId).distinct().toList())
                .stream().collect(Collectors.toMap(SysDept::getId, SysDept::getDeptName));

        List<ScheduleVO> vos = rows.stream().map(s -> {
            ScheduleVO vo = new ScheduleVO();
            vo.setId(s.getId());
            vo.setDoctorId(s.getDoctorId());
            SysDoctor d = doctors.get(s.getDoctorId());
            // 医生可能被删除或查不到，这里做空判断，避免 NullPointerException
            if (d != null) {
                vo.setDoctorName(d.getDoctorName());
                vo.setDeptName(deptNames.get(d.getDeptId()));
            }
            vo.setWorkDate(s.getWorkDate());
            vo.setPeriod(s.getPeriod());
            // 把 1/2 翻译成中文，1 以外一律当下午（当前枚举只有两种取值）
            vo.setPeriodText(Integer.valueOf(1).equals(s.getPeriod()) ? "上午" : "下午");
            vo.setTotal(s.getTotal());
            vo.setRemain(s.getRemain());
            vo.setStatus(s.getStatus());
            return vo;
        }).toList();

        // 分页信息（页码、每页条数、总条数）沿用原 Page，只把 records 换成 VO 列表，
        // 这样既保留了分页元数据，又不用让前端看到 SysSchedule 实体
        Page<ScheduleVO> result = Page.of(page.getPageNumber(), page.getPageSize(), page.getTotalRow());
        result.setRecords(vos);
        return result;
    }

    /**
     * 查询某个排班下的所有号源。
     *
     * @param scheduleId 排班 id
     * @return 号源列表（SlotVO），按号序升序
     */
    @Override
    public List<SlotVO> listSlots(Long scheduleId) {
        // 先确认排班存在，否则“排班不存在”和“排班存在但没有号源”会返回同样的空列表，难以排查
        if (getById(scheduleId) == null) {
            throw new BusinessException("排班不存在");
        }
        // 按号序升序返回，保证前端看到的号是从 1 开始连续排列的
        List<SysSlot> slots = slotService.list(QueryWrapper.create()
                .eq("schedule_id", scheduleId)
                .orderBy("seq_no", true));
        // 实体转 VO：只把前端需要的字段交出去，不暴露 createTime/updateTime/lockExpire
        return slots.stream().map(s -> {
            SlotVO vo = new SlotVO();
            vo.setId(s.getId());
            vo.setSeqNo(s.getSeqNo());
            vo.setStatus(s.getStatus());
            return vo;
        }).toList();
    }

    /**
     * 停诊：把排班状态改成 0。
     *
     * <p>只标记状态、不物理删除，历史挂号记录还能关联到这条排班；
     * 后续挂号逻辑应判断 status=0 时不允许再选号。</p>
     *
     * @param scheduleId 排班 id
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void stopSchedule(Long scheduleId) {
        SysSchedule schedule = getById(scheduleId);
        if (schedule == null) {
            throw new BusinessException("排班不存在");
        }
        // 停诊前先看有没有号已经被占用（status=1 或 2）。
        // 已经挂出去的号不能让排班直接作废，否则患者无法就诊也无法退号，
        // 这类校验必须放在写库之前，避免“先改了状态再判断”的脏数据。
        // 号源状态：1 = 锁定中（待确认），2 = 已挂号。
        // 两种都说明号已被人占住：停诊后前者无法确认、后者无法就诊/退号，
        // 所以必须一起拦，不能只拦 status=1。

        long occupied = slotService.count(QueryWrapper.create()
                .eq("schedule_id",scheduleId)
                .in("status",1,2)
        );
        if (occupied>0){
            throw new BusinessException("该排班已有患者挂号或号源被锁定，不能停诊");
        }

        schedule.setStatus(0);
        // 按主键更新，只会改 status 等非 null 字段
        updateById(schedule);
    }

    /**
     * 查询单条排班详情。
     *
     * <p>为什么不直接返回实体：前端要显示医生姓名、科室名和“上午/下午”，
     * 这些字段不在 sys_schedule 里，需要在这里翻译好。</p>
     */

    @Override
    public ScheduleVO getSchedule(Long scheduleId){
        SysSchedule schedule = getById(scheduleId);
        if (schedule == null){
            throw new BusinessException("排班不存在");
        }
        ScheduleVO vo = new ScheduleVO();
        vo.setId(schedule.getId());
        vo.setDoctorId(schedule.getDoctorId());
        vo.setWorkDate(schedule.getWorkDate());
        vo.setPeriod(schedule.getPeriod());
        //1=上午，2=下午，只在这里翻译一次，前端不再写if/else
        vo.setPeriodText(Integer.valueOf(1).equals(schedule.getPeriod())?"上午":"下午");
        vo.setTotal(schedule.getTotal());
        vo.setRemain(schedule.getRemain());
        vo.setStatus(schedule.getStatus());
        //单条详情按主键查两次就够了，不需要像分页那样做批量翻译
        SysDoctor doctor=doctorService.getById(schedule.getDoctorId());
        if (doctor!=null){
            vo.setDoctorName(doctor.getDoctorName());
            SysDept dept = deptService.getById(doctor.getDeptId());
            if (dept!=null){
                vo.setDeptName(dept.getDeptName());
            }
        }
        return vo;
    }

    /**
     * 修改排班。
     *
     * <p>三步：校验能不能改 → 改排班 → 同步号源；三步在同一事务里，失败整体回滚。</p>
     */

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSchedule(Long scheduleId,ScheduleForm form) {
        SysSchedule schedule = getById(scheduleId);
        if (schedule == null) {
            throw new BusinessException("排班不存在");
        }
        // 1. 不允许换医生：挂号单里已经快照了 doctor_id、dept_id、reg_fee，
        //    把排班改到别人名下，历史挂号记录就会自相矛盾（查详情时医生对不上）

        if (!schedule.getDoctorId().equals(form.getDoctorId())) {
            throw new BusinessException("不能修改排班医生，请停诊后重新排班");
        }

        // 2. 号被占用时（1=锁定中，2=已挂号）不能改日期/时段/号数：
        //    改日期会让患者手里的号错位，改号数会让已挂的单失去对应号源
        long occupied = slotService.count(QueryWrapper.create()
                .eq("schedule_id", scheduleId)
                .in("status", 1, 2)
        );
        if (occupied > 0) {
            throw new BusinessException("该排班已有患者挂号，或号源被锁定，不能修改");
        }
        //3. 同医生同日期同时段仍然只能有一条，排除自己（否则“只改号数”会被误判重复）
        long exists = count(QueryWrapper.create()
                .eq("doctor_id", form.getDoctorId())
                .eq("work_date", form.getWorkDate())
                .eq("period", form.getPeriod())
                .ne("id", scheduleId)
        );
        if (exists > 0) {
            throw new BusinessException("该医生当天该时段已排班");
        }

        // 4. 覆盖允许修改的字段
        schedule.setWorkDate(form.getWorkDate());
        schedule.setPeriod(form.getPeriod());
        schedule.setTotal(form.getTotal());
        //前面已经确认没有占用，所以剩余号数直接等于总号数
        schedule.setRemain(form.getTotal());
        schedule.setUpdateTime(LocalDateTime.now());
        // 并发兜底：两个请求同时改成同一个“医生+日期+时段”，由 uk_schedule 拦下后一个
        try {
            updateById(schedule);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("该医生当天该时段已排班");
        }
        //5.排班改了，号源跟着同步
        syncSlots(scheduleId, form.getTotal());
    }
    /**
     * 把某个排班的号源同步成 1~newTotal。
     *
     * <p>做法是按号序逐号比对：号序超过 newTotal 的删掉，1~newTotal 里缺的补上。
     * 不直接用“新旧差值”去加/减，是因为中间可能有空洞（比如手工清理过号源），
     * 逐号比对才能保证最终号源一定是连续的 1..newTotal。</p>
     */

    private void syncSlots(Long scheduleId,int newTotal){
        List<SysSlot> slots = slotService.list(QueryWrapper.create()
                .eq("schedule_id",scheduleId)
                .orderBy("seq_no",true)
        );
        //已有号序集合，后面用来判断缺哪几个
        Map<Integer,SysSlot> existsBySeq = slots.stream()
                .collect(Collectors.toMap(SysSlot::getSeqNo,s->s));
        //6.1删掉超出新总数的号(调用前已确认没有占用，删的都是status=0)
        List<Long> deleteIds = slots.stream()
                .filter(s->s.getSeqNo() >newTotal)
                .map(SysSlot::getId)
                .toList();
        if (!deleteIds.isEmpty()){
            slotService.removeByIds(deleteIds);
        }

        // 6.2 补齐 1~newTotal 中缺少的号，状态默认 0=可挂号
        List<SysSlot> insertList = new ArrayList<>();
        for (int seq=1;seq<=newTotal;seq++){
            if (!existsBySeq.containsKey(seq)){
                SysSlot slot = new SysSlot();
                slot.setScheduleId(scheduleId);
                slot.setSeqNo(seq);
                slot.setStatus(0);
                insertList.add(slot);
            }
        }
        if (!insertList.isEmpty()){
            slotService.saveBatch(insertList);
        }
    }

    /**
     * 恢复出诊
     *
     */

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resumeSchedule(Long scheduleId){
        SysSchedule schedule = getById(scheduleId);
        if (schedule == null){
            throw new BusinessException("排班不存在");
        }
        // 已经是出诊状态就直接返回：接口做成幂等，前端重复点击不会报错
        if (Integer.valueOf(1).equals(schedule.getStatus())){
            return;
        }
        // 过去的日期恢复出诊没意义，挂号入口本来也会拦“不能挂过去的号”
        if (schedule.getWorkDate().isBefore(LocalDate.now())){
            throw  new BusinessException("不能恢复过去日期的排班");
        }
        // 医生停用时不允许恢复，否则等于绕过“停用医生不能挂号”的限制
        SysDoctor doctor = doctorService.getById(schedule.getDoctorId());
        if (doctor == null|| !Boolean.TRUE.equals(doctor.getEnabled())){
            throw new BusinessException("该医生已停用，不能恢复出诊");
        }
        schedule.setStatus(1);
        schedule.setUpdateTime(LocalDateTime.now());
        updateById(schedule);
    }

}
