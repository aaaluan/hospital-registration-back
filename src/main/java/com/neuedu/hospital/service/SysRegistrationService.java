package com.neuedu.hospital.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.service.IService;
import com.neuedu.hospital.entity.SysRegistration;
import com.neuedu.hospital.vo.LockVO;
import com.neuedu.hospital.vo.RegistrationForm;
import com.neuedu.hospital.vo.RegistrationVO;

/**
 * 挂号业务接口。
 *
 * <p>挂号拆成三步，是为了让“抢号”和“确认”这两个动作都能独立失败：
 * 1）锁号：先占住一个号，给用户 10 分钟确认；
 * 2）确认：真正完成挂号；
 * 3）取消 / 超时：把号放回去，别人还能挂。</p>
 */
public interface SysRegistrationService extends IService<SysRegistration> {

    /**
     * 锁号：占用一个可用号源，并生成“锁定中”的挂号单。
     *
     * @param form 患者信息 + 排班 id
     * @return 挂号单 id、号源 id、号序、过期时间
     */
    LockVO lock(RegistrationForm form);

    /**
     * 确认挂号：把锁定的号正式挂出。
     *
     * @param registrationId 挂号单 id
     */
    void confirm(Long registrationId);

    /**
     * 取消挂号：释放号源、退回剩余号数。
     *
     * @param registrationId 挂号单 id
     */
    void cancel(Long registrationId);

    /**
     * 分页查询挂号记录。
     *
     * @param pageNo   页码
     * @param pageSize 每页条数
     * @param status   状态过滤，null 表示全部
     * @return 分页结果（records 为 RegistrationVO）
     */
    Page<RegistrationVO> pageRegistration(int pageNo, int pageSize, Integer status);

    /**
     * 查询单条挂号详情。
     *
     * @param registrationId 挂号单 id
     * @return 挂号详情（患者、医生、科室、排班、号序都已翻译好）
     */
    RegistrationVO getRegistration(Long registrationId);

    /**
     * 释放所有锁超时的号源，返回释放条数。由定时任务调用。
     *
     * @return 本次释放的号源数量
     */
    int releaseExpired();

}
