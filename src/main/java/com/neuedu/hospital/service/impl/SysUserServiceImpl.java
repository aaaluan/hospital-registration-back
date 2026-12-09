package com.neuedu.hospital.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.neuedu.hospital.common.LoginUser;
import com.neuedu.hospital.common.Md5Util;
import com.neuedu.hospital.common.exception.BusinessException;
import com.neuedu.hospital.entity.SysUser;
import com.neuedu.hospital.mapper.SysUserMapper;
import com.neuedu.hospital.service.SysUserService;
import com.neuedu.hospital.vo.LoginForm;
import com.neuedu.hospital.vo.LoginVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 用户与登录业务实现。
 *
 * <p>会话与 token 由 Sa-Token 管理（默认存 JVM 内存，重启后失效；
 * 需要持久化时引入 sa-token-redis 即可，业务代码不用改）。</p>
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {
    private static final Logger log= LoggerFactory.getLogger(SysUserServiceImpl.class);
    /** 会话里保存登录业务信息的 key */
    private static final String SESSION_LOGIN_USER = "loginUser";

    @Override
    public LoginVO login(LoginForm form){
        SysUser user = getOne(QueryWrapper.create().eq("username",form.getUsername()));
        // 用户不存在和密码错误返回同一句话，避免别人拿提示去试探哪些账号存在。
        // 校验时必须用库里保存的盐做同样的运算：md5(盐 + 明文)
        if (user==null
        ||!Md5Util.hash(user.getSalt(),form.getPassword()).equalsIgnoreCase(user.getPassword())){
            throw new BusinessException("用户名或密码错误");
        }
        if (!Boolean.TRUE.equals(user.getEnabled())){
            throw new BusinessException("账号已经停用,请联系管理员");
        }
        // 核心一行：告诉 Sa-Token “这个 id 登录了”，token 由框架生成和管理。
        // 这里用用户主键作为登录标识，后续 StpUtil.getLoginIdAsLong() 拿到的也是它
        StpUtil.login(user.getId());
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(user.getId());
        loginUser.setUsername(user.getUsername());
        loginUser.setRole(user.getRole());
        loginUser.setDoctorId(user.getDoctorId());
        loginUser.setPatientId(user.getPatientId());
        loginUser.setExpireAt(LocalDateTime.now().plusSeconds(Math.max(StpUtil.getTokenActiveTimeout(),0)));
        // 业务信息放进 Sa-Token 会话，后续取当前用户不用每次查库
        StpUtil.getSession().set(SESSION_LOGIN_USER,loginUser);

        LoginVO vo = new LoginVO();
        vo.setToken(StpUtil.getTokenValue());
        vo.setUserId(user.getId());
        vo.setUserName(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRole(user.getRole());
        vo.setDoctorId(user.getDoctorId());
        vo.setPatientId(user.getPatientId());
        vo.setExpireAt(loginUser.getExpireAt());
        log.info("用户 {} 登录成功", user.getUsername());
        return vo;
    }
    @Override
    public void logout(){
        //注销当前请求携带的token
        StpUtil.logout();
    }
    @Override
    public LoginUser getCurrentUser(){
        // 未登录时 StpUtil.getSession() 会抛 NotLoginException，由全局异常处理器转成 401
        Object value = StpUtil.getSession().get(SESSION_LOGIN_USER);
        return value instanceof LoginUser loginUser ?loginUser : null;
    }
}
