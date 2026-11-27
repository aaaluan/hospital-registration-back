package com.neuedu.hospital.vo;

import java.time.LocalDateTime;

/**
 * 健康检查返回数据
 *
 * @param application 应用名称
 * @param version     应用版本
 * @param status      服务状态
 * @param serverTime  服务端时间
 */
public record HealthVO(String application, String version, String status, LocalDateTime serverTime) {
}
