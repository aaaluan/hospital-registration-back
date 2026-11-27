package com.neuedu.hospital.controller;

import com.neuedu.hospital.common.Result;
import com.neuedu.hospital.service.HealthService;
import com.neuedu.hospital.vo.HealthVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 健康检查接口
 */
@RestController
@RequestMapping("/api")
public class HealthController {

    private final HealthService healthService;

    public HealthController(HealthService healthService) {
        this.healthService = healthService;
    }

    @GetMapping("/health")
    public Result<HealthVO> health() {
        return Result.success(healthService.check());
    }

}
