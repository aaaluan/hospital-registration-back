package com.neuedu.hospital.vo;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * 新增排班的请求表单。
 *
 * <p>只接收“排班必要信息”，remain（剩余号数）和 status（状态）不在这里传，
 * 由后端根据 total 和默认状态生成，避免前端伪造“剩余号数”。</p>
 */
@Data
public class ScheduleForm {

    /** 出诊医生 id，必须是已存在的医生 */
    @NotNull(message = "医生不能为空")
    private Long doctorId;

    /** 出诊日期；@FutureOrPresent 禁止给已经过去的日期排班 */
    @NotNull(message = "出诊日期不能为空")
    @FutureOrPresent(message = "不能给过去的日期排班")
    private LocalDate workDate;

    /** 时段：1=上午，2=下午；用 @Min/@Max 把取值限制在 1~2 之间 */
    @NotNull(message = "时段不能为空")
    @Min(value = 1, message = "时段只能是1或者2")
    @Max(value = 2, message = "时段只能是1或者2")
    private Integer period;

    /** 号源总数：至少要放 1 个号，单时段最多 100 个，防止一次生成过多号源记录 */
    @NotNull(message = "号源总数不能为空")
    @Min(value = 1, message = "至少放1个号")
    @Max(value = 100, message = "单段时间最多100个号")
    private Integer total;

}
