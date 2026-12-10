package com.neuedu.hospital.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.mybatisflex.core.paginate.Page;
import com.neuedu.hospital.common.Result;
import com.neuedu.hospital.service.SysScheduleService;
import com.neuedu.hospital.vo.ScheduleForm;
import com.neuedu.hospital.vo.ScheduleVO;
import com.neuedu.hospital.vo.SlotVO;
import jakarta.validation.Valid;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 排班与号源接口。
 *
 * <p>Controller 只做三件事：接收参数、调用 Service、包统一返回 Result，
 * 不写业务判断，保证分层清晰。</p>
 */
@RestController
@RequestMapping("/api/schedule")
public class SysScheduleController {

    private final SysScheduleService sysScheduleService;

    public SysScheduleController(SysScheduleService sysScheduleService) {
        this.sysScheduleService = sysScheduleService;
    }

    /**
     * 新增排班（同时生成号源）。
     *
     * @param form 排班表单，@Valid 会触发 ScheduleForm 上的校验注解
     * @return 成功时 data 为 null
     */
    @SaCheckRole("ADMIN")
    @PostMapping
    public Result<Void> add(@Valid @RequestBody ScheduleForm form) {
        sysScheduleService.createSchedule(form);
        return Result.success();
    }

    /**
     * 分页查询排班。
     *
     * @param pageNo   页码，为空或小于 1 时按 1 处理
     * @param pageSize 每页条数，为空、小于 1 或超过 100 时按 10 处理（限制上限防止一次查太多）
     * @param doctorId 医生过滤，可空
     * @param date     日期过滤，格式必须是 yyyy-MM-dd（@DateTimeFormat 负责把字符串转成 LocalDate）
     * @return 分页结果
     */
    @GetMapping("/page")
    public Result<Page<ScheduleVO>> page(Integer pageNo, Integer pageSize, Long doctorId,
                                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        // 在入口处把分页参数兜底，Service 层就不用再关心 null 和越界
        int no = (pageNo == null || pageNo < 1) ? 1 : pageNo;
        int size = (pageSize == null || pageSize < 1 || pageSize > 100) ? 10 : pageSize;
        return Result.success(sysScheduleService.pageSchedule(no, size, doctorId, date));
    }

    /**
     * 查看某个排班下的号源列表。
     *
     * @param id 路径中的排班 id
     * @return 号源列表
     */
    @GetMapping("/{id}/slots")
    public Result<List<SlotVO>> slots(@PathVariable Long id) {
        return Result.success(sysScheduleService.listSlots(id));
    }

    /**
     * 停诊。
     *
     * @param id 路径中的排班 id
     * @return 成功时 data 为 null
     */
    @SaCheckRole("ADMIN")
    @PutMapping("/{id}/stop")
    public Result<Void> stop(@PathVariable Long id) {
        sysScheduleService.stopSchedule(id);
        return Result.success();
    }
    /**
     * 排班详情（前端编辑回显用）。
     *
     * @param id 排班 id
     */
    @GetMapping("/{id}")
    public Result<ScheduleVO> detail(@PathVariable Long id){
        return Result.success(sysScheduleService.getSchedule(id));
    }
    /**
     * 修改排班：只能改日期、时段、总号数，且当前不能有任何号被占用。
     *
     * @param id   排班 id
     * @param form 排班表单，@Valid 触发日期不能是过去、时段 1~2、号数 1~100 等校验
     */

    @SaCheckRole("ADMIN")
    @PutMapping("/{id}")
    public  Result<Void> update(@PathVariable Long id,@Valid @RequestBody ScheduleForm form){
        sysScheduleService.updateSchedule(id,form);
        return Result.success();
    }



    /**
     * 恢复出诊：把停诊的排班重新开放。
     *
     * @param id 排班 id
     */
    @SaCheckRole("ADMIN")
    @PutMapping("/{id}/resume")
    public Result<Void> resume(@PathVariable Long id){
        sysScheduleService.resumeSchedule(id);
        return Result.success();
    }

}
