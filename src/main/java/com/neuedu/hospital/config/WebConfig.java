package com.neuedu.hospital.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 配置：注册 Sa-Token 登录拦截器。
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // SaInterceptor：进入 /api/** 之前先执行 checkLogin()，
        // 没登录会抛 NotLoginException，由全局异常处理器统一转成 code=401
        registry.addInterceptor(new SaInterceptor(handler -> StpUtil.checkLogin()))
                .addPathPatterns("/api/**")
                // 登录与健康检查不需要 token
                .excludePathPatterns("/api/auth/login", "/api/health");
    }

}
