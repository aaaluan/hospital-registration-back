package com.neuedu.hospital;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 医院挂号系统启动类
 */
@SpringBootApplication
@MapperScan("com.neuedu.hospital.mapper")
// 开启定时任务：挂号模块用它释放“锁号后超时未确认”的号源
@EnableScheduling
// 开启 Spring Cache：有了它，@Cacheable / @CacheEvict 才会生效
@EnableCaching
public class HospitalRegistrationApplication {

    public static void main(String[] args) {
        SpringApplication.run(HospitalRegistrationApplication.class, args);
    }

}
