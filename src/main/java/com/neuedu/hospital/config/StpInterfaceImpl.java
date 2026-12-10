package com.neuedu.hospital.config;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpInterface;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * Sa-Token 的角色数据源。
 *
 * <p>框架自己不知道"谁是管理员"，@SaCheckRole("ADMIN") 执行时会回调本类的
 * getRoleList()，如果返回的列表里没有 ADMIN，就抛 NotRoleException。
 * 所以我们只要在这里把登录人的角色告诉框架即可。</p>
 */
@Component
public class StpInterfaceImpl implements StpInterface {

    /**
     * 权限点列表：本项目只做"角色级"控制，不做细到 dept:delete 的权限点，
     * 所以这里返回空列表，不影响 @SaCheckRole 使用。
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        return Collections.emptyList();
    }

    /**
     * 返回当前登录人的角色列表。
     *
     * <p>登录成功时我们已经把 role 以 String 形式写进 Sa-Token 会话，
     * 这里按 loginId 取会话就能拿到，不需要每次查数据库。</p>
     *
     * <p>注意参数是 loginId，不是 sessionId，所以必须用 getSessionByLoginId。
     * 也不能用 StpUtil.getLoginId() 代替，因为框架会用各种 loginId 来查
     * （比如踢人下线时）。</p>
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        SaSession session = StpUtil.getSessionByLoginId(loginId);
        Object role = session.get("role");
        // 只有非空字符串才算有效角色，避免会话里残留脏数据导致误放行
        if (role instanceof String roleName && !roleName.isBlank()) {
            return List.of(roleName);
        }
        return Collections.emptyList();
    }
}
