package com.neuedu.hospital.service;

import com.mybatisflex.core.service.IService;
import com.neuedu.hospital.common.LoginUser;
import com.neuedu.hospital.entity.SysUser;
import com.neuedu.hospital.vo.LoginForm;
import com.neuedu.hospital.vo.LoginVO;

/**
 * 用户与登录业务接口。
 *
 * <p>token 的生成、校验、注销都交给 Sa-Token，业务层只负责校验密码和保存业务信息。</p>
 */
public interface SysUserService extends IService<SysUser> {

    /**
     * 登录：校验用户名密码，登录成功后由 Sa-Token 生成 token。
     *
     * @param form 登录表单
     * @return token 与用户信息
     */
    LoginVO login(LoginForm form);

    /**
     * 退出登录：由 Sa-Token 注销当前 token。
     */
    void logout();

    /**
     * 获取当前登录用户。
     *
     * @return 登录会话信息；未登录时由 Sa-Token 抛出 NotLoginException
     */
    LoginUser getCurrentUser();

}