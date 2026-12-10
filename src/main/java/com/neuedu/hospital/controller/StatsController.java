package com.neuedu.hospital.controller;

import com.neuedu.hospital.common.Result;
import com.neuedu.hospital.service.StatsService;
import com.neuedu.hospital.vo.StatsVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 首页数据看板接口。
 *
 * <p>统计范围随登录角色变化，由 Service 层统一处理，前端只负责展示。</p>
 */
@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    /**
     * 当前登录人的首页统计。
     */
    @GetMapping("/summary")
    public Result<StatsVO> summary() {
        return Result.success(statsService.summary());
    }
}
