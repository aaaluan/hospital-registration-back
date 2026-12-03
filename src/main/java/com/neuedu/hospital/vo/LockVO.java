package com.neuedu.hospital.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 锁号成功的返回结果。
 *
 * <p>为什么要返回 expireAt？前端要显示“请在 xx:xx 前完成确认”，
 * 而不是让前端自己猜 10 分钟。锁定时间由后端统一控制，前后端只共享结果。</p>
 */
@Data
public class LockVO {

    /** 挂号单 id，确认/取消接口都要用它 */
    private Long registrationId;

    /** 锁定的号源 id */
    private Long slotId;

    /** 号序，前端显示“第 3 号” */
    private Integer seqNo;

    /** 锁定过期时间 */
    private LocalDateTime expireAt;

}
