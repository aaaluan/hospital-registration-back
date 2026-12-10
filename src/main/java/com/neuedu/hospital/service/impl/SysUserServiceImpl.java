package com.neuedu.hospital.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.neuedu.hospital.common.LoginUser;
import com.neuedu.hospital.common.Md5Util;
import com.neuedu.hospital.common.exception.BusinessException;
import com.neuedu.hospital.entity.SysDoctor;
import com.neuedu.hospital.entity.SysUser;
import com.neuedu.hospital.mapper.SysDoctorMapper;
import com.neuedu.hospital.mapper.SysUserMapper;
import com.neuedu.hospital.service.SysUserService;
import com.neuedu.hospital.vo.LoginForm;
import com.neuedu.hospital.vo.LoginVO;
import com.neuedu.hospital.vo.UserCreateForm;
import com.neuedu.hospital.vo.UserVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户与登录业务实现。
 *
 * <p>会话与 token 由 Sa-Token 管理（默认存 JVM 内存，重启后失效；
 * 需要持久化时引入 sa-token-redis 即可，业务代码不用改）。</p>
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    /** 校验"医生是否真实存在"用，只注入 Mapper，避免和 SysDoctorServiceImpl 互相依赖 */
    private final SysDoctorMapper sysDoctorMapper;

    public SysUserServiceImpl(SysDoctorMapper sysDoctorMapper) {
        this.sysDoctorMapper = sysDoctorMapper;
    }

    private static  final String ROLE_DOCTOR="DOCTOR";
    private static final String ROLE_PATIENT="PATIENT";

    @Override
    public void createUser(UserCreateForm form) {
        // 1. 角色只允许医生/患者，统一转大写，避免前端传 doctor 这种大小写不一致
        String role = form.getRole() == null ? "" : form.getRole().trim().toUpperCase();
        if (!ROLE_DOCTOR.equals(role) && !ROLE_PATIENT.equals(role)) {
            throw new BusinessException("只能创建医生(DOCTOR)或患者(PATIENT)账号");
        }

        SysUser user = new SysUser();
        user.setUsername(form.getUsername().trim());
        user.setRole(role);
        // 真实姓名没传就用用户名兜底，保证页面上不出现空名字
        user.setRealName(form.getRealName() == null || form.getRealName().isBlank()
                ? user.getUsername() : form.getRealName().trim());

        if (ROLE_DOCTOR.equals(role)) {
            // 医生账号必须绑定医生，否则登录后不知道这个账号对应哪个医生
            if (form.getDoctorId() == null) {
                throw new BusinessException("医生账号必须绑定医生 id");
            }
            SysDoctor doctor = sysDoctorMapper.selectOneById(form.getDoctorId());
            if (doctor == null) {
                throw new BusinessException("绑定的医生不存在");
            }
            // 一个医生只允许开一个账号，否则后续"医生只看自己排班"会分不清是哪个账号
            long bound = count(QueryWrapper.create().eq("doctor_id", form.getDoctorId()));
            if (bound > 0) {
                throw new BusinessException("该医生已经开通过账号");
            }
            user.setDoctorId(form.getDoctorId());
        } else {
            user.setPatientId(form.getPatientId());
        }

        // 2. 密码加盐：每个账号一个随机盐，库里只存 md5(盐+明文)，不存明文
        String salt = Md5Util.newSalt();
        user.setSalt(salt);
        user.setPassword(Md5Util.hash(salt, form.getPassword()));

        user.setEnabled(true);
        LocalDateTime now = LocalDateTime.now();
        user.setCreateTime(now);
        user.setUpdateTime(now);

        // 3. 用户名重复靠数据库唯一索引 uk_user_username 兜底，
        //    这里把 23505 翻译成业务提示，而不是让用户看到 500
        try {
            save(user);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("用户名已存在");
        }
    }

    /**
     * 账号分页：第三个参数是“条件是否生效”，传 false 时整段 where 会被省略，
     * 这样查询条件全是可选的，也不用在 Java 里拼 if。
     */
    @Override
    public Page<UserVO> pageUser(int pageNo, int pageSize, String username, String role, Boolean enabled) {
        QueryWrapper wrapper = QueryWrapper.create()
                .like("username", username, username != null && !username.isBlank())
                .eq("role", role, role != null && !role.isBlank())
                .eq("enabled", enabled, enabled != null)
                .orderBy("id", true);
        Page<SysUser> page = page(Page.of(pageNo, pageSize), wrapper);

        // 实体 -> VO：丢掉 password / salt，避免敏感字段出现在接口响应里
        List<UserVO> vos = page.getRecords().stream().map(u -> {
            UserVO vo = new UserVO();
            vo.setId(u.getId());
            vo.setUsername(u.getUsername());
            vo.setRealName(u.getRealName());
            vo.setRole(u.getRole());
            vo.setDoctorId(u.getDoctorId());
            vo.setPatientId(u.getPatientId());
            vo.setEnabled(u.getEnabled());
            vo.setCreateTime(u.getCreateTime());
            return vo;
        }).toList();

        // 保留原分页元数据（页码/每页条数/总条数），只替换 records
        Page<UserVO> result = Page.of(page.getPageNumber(), page.getPageSize(), page.getTotalRow());
        result.setRecords(vos);
        return result;
    }

    @Override
    public void changeEnabled(Long userId, Boolean enabled) {
        if (enabled == null) {
            throw new BusinessException("enabled 不能为空");
        }
        SysUser user = getById(userId);
        if (user == null) {
            throw new BusinessException("账号不存在");
        }
        // 管理员把自己停用后就再也登不进来了，这里直接拒绝
        if (!enabled && userId.equals(StpUtil.getLoginIdAsLong())) {
            throw new BusinessException("不能停用当前登录账号");
        }
        user.setEnabled(enabled);
        user.setUpdateTime(LocalDateTime.now());
        updateById(user);
    }

    @Override
    public void resetPassword(Long userId, String newPassword) {
        if (newPassword == null || newPassword.length() < 6 || newPassword.length() > 32) {
            throw new BusinessException("密码长度必须在 6~32 位之间");
        }
        SysUser user = getById(userId);
        if (user == null) {
            throw new BusinessException("账号不存在");
        }
        // 重置密码时换一把新盐：即使旧密码哈希泄露，也不能拿来反推出新密码
        String salt = Md5Util.newSalt();
        user.setSalt(salt);
        user.setPassword(Md5Util.hash(salt, newPassword));
        user.setUpdateTime(LocalDateTime.now());
        updateById(user);
    }

    @Override
    public void changePassword(String oldPassword, String newPassword) {
        // 当前登录人只能改自己的密码，用户 id 从会话里取，不接受前端传入
        SysUser user = getById(StpUtil.getLoginIdAsLong());
        if (user == null) {
            throw new BusinessException("账号不存在");
        }
        // 校验原密码：算法必须和登录时一致，md5(盐 + 明文)
        if (!Md5Util.hash(user.getSalt(), oldPassword).equalsIgnoreCase(user.getPassword())) {
            throw new BusinessException("原密码不正确");
        }
        // 新旧密码相同没必要改，也避免用户误以为修改成功
        if (Md5Util.hash(user.getSalt(), newPassword).equalsIgnoreCase(user.getPassword())) {
            throw new BusinessException("新密码不能与原密码相同");
        }
        // 修改密码同样换新盐，旧哈希立即失效
        String salt = Md5Util.newSalt();
        user.setSalt(salt);
        user.setPassword(Md5Util.hash(salt, newPassword));
        user.setUpdateTime(LocalDateTime.now());
        updateById(user);
    }

    /**
     * 以下三个方法都是给“数据隔离”用的：各 Service 不需要再关心会话结构，
     * 统一从这里拿当前登录人的角色和绑定 id。
     */
    @Override
    public String getCurrentRole() {
        Object role = StpUtil.getSession().get("role");
        return role instanceof String s ? s : "";
    }

    @Override
    public Long getCurrentDoctorId() {
        return parseId(StpUtil.getSession().get("doctorId"));
    }

    @Override
    public Long getCurrentPatientId() {
        return parseId(StpUtil.getSession().get("patientId"));
    }

    /**
     * 会话里存的是字符串（Redis 反序列化不依赖自定义类型），这里统一转 Long。
     */
    private Long parseId(Object value) {
        if (value instanceof String s && !s.isBlank()) {
            try {
                return Long.valueOf(s);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    @Override
    public void bindCurrentPatient(Long patientId) {
        // 只更新 patient_id 和 update_time，其余字段为 null 时 MyBatis-Flex 会忽略
        SysUser user = new SysUser();
        user.setId(StpUtil.getLoginIdAsLong());
        user.setPatientId(patientId);
        user.setUpdateTime(LocalDateTime.now());
        updateById(user);
        // 同步会话：否则本次请求后续再读 patientId 还是旧值
        StpUtil.getSession().set("patientId", String.valueOf(patientId));
    }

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
        // 单独再存一份角色字符串，给 StpInterfaceImpl 做 @SaCheckRole 判断用。
        // 与上面的 loginUser 对象分开存，是为了让 Redis 反序列化不依赖自定义类型。
        StpUtil.getSession().set("role", user.getRole());
        // 数据隔离要用到 doctorId / patientId，同样存字符串：null 存空串，读的时候统一解析
        StpUtil.getSession().set("doctorId", user.getDoctorId() == null ? "" : user.getDoctorId().toString());
        StpUtil.getSession().set("patientId", user.getPatientId() == null ? "" : user.getPatientId().toString());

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
