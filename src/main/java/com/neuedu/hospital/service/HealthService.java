package com.neuedu.hospital.service;

import com.neuedu.hospital.vo.HealthVO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 健康检查业务
 */
@Service
public class HealthService {

    private final Environment environment;
    private final String version;

    public HealthService(Environment environment,
                         @Value("${app.version:0.0.1-SNAPSHOT}") String version) {
        this.environment = environment;
        this.version = version;
    }

    public HealthVO check() {
        String applicationName = environment.getProperty("spring.application.name", "hospital-registration-back");
        return new HealthVO(applicationName, version, "UP", LocalDateTime.now());
    }

}
