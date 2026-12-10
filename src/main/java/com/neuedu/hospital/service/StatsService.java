package com.neuedu.hospital.service;

import com.neuedu.hospital.vo.StatsVO;

/**
 * 首页数据看板业务接口。
 */
public interface StatsService {

    /**
     * 统计当前登录人可见的首页指标。
     *
     * @return 科室、医生、今日排班、今日挂号、待确认等数量
     */
    StatsVO summary();
}
