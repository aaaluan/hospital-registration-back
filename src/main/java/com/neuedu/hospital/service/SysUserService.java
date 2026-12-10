package com.neuedu.hospital.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.service.IService;
import com.neuedu.hospital.common.LoginUser;
import com.neuedu.hospital.entity.SysUser;
import com.neuedu.hospital.vo.LoginForm;
import com.neuedu.hospital.vo.LoginVO;
import com.neuedu.hospital.vo.UserCreateForm;
import com.neuedu.hospital.vo.UserVO;

/**
 * 用户与登录业务接口。
 *
 * <p>token 的生成、校验、注销都交给 Sa-Token，业务层只负责校验密码和保存业务信息。</p>
 */
public interface SysUserService extends IService<SysUser> {


    /**
     * 管理员开通账号（只允许开医生/患者账号）。
     *
     * @param form 账号表单
     */
    void createUser(UserCreateForm form);

    /**
     * 账号分页查询（管理员）。
     *
     * @param pageNo   页码
     * @param pageSize 每页条数
     * @param username 用户名模糊查询，可空
     * @param role     角色过滤，可空
     * @param enabled  启用状态过滤，可空
     * @return 分页结果（records 为 UserVO，不含密码）
     */
    Page<UserVO> pageUser(int pageNo, int pageSize, String username, String role, Boolean enabled);

    /**
     * 启用/停用账号（管理员）。
     *
     * @param userId  账号 id
     * @param enabled true=启用，false=停用
     */
    void changeEnabled(Long userId, Boolean enabled);

    /**
     * 重置密码（管理员）。
     *
     * @param userId      账号 id
     * @param newPassword 新明文密码，服务端会重新生成盐再存哈希
     */
    void resetPassword(Long userId, String newPassword);

    /**
     * 修改当前登录人自己的密码。
     *
     * @param oldPassword 原密码，用于确认是本人操作
     * @param newPassword 新密码，服务端重新生成盐再存哈希
     */
    void changePassword(String oldPassword, String newPassword);

    /**
     * 当前登录人的角色，未登录或无角色时返回空字符串。
     */
    String getCurrentRole();

    /**
     * 当前登录人绑定的医生 id；不是医生账号或未绑定时返回 null。
     */
    Long getCurrentDoctorId();

    /**
     * 当前登录人绑定的患者 id；不是患者账号或未绑定时返回 null。
     */
    Long getCurrentPatientId();

    /**
     * 把当前登录的患者账号绑定到患者档案（首次挂号时自动调用）。
     *
     * @param patientId 患者档案 id
     */
    void bindCurrentPatient(Long patientId);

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