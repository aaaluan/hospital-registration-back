package com.neuedu.hospital.controller;

import com.neuedu.hospital.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 健康检查接口：前端首页“检查后端连通性”使用，也可用于部署探活。
 */
@RestController
@RequestMapping("/api/health")
public class HealthController {

    @Value("${spring.application.name:hospital-registration-back}")
    private String application;

    @Value("${app.version:0.0.1-SNAPSHOT}")
    private String version;

    @GetMapping
    public Result<Map<String, Object>> health() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("application", application);
        data.put("version", version);
        data.put("status", "UP");
        data.put("serverTime", LocalDateTime.now());
        return Result.success(data);
    }
}
