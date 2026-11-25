package com.fruitsales.service.impl;

import com.fruitsales.common.PageResult;
import com.fruitsales.entity.BalanceLog;
import com.fruitsales.entity.SysMenu;
import com.fruitsales.entity.SysUser;
import com.fruitsales.mapper.BalanceLogMapper;
import com.fruitsales.mapper.SysUserMapper;
import com.fruitsales.service.SysMenuService;
import com.fruitsales.service.SysUserService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 系统用户服务实现类
 * 实现用户相关的业务逻辑，包括登录、注册、增删改查等
 */
@Service
public class SysUserServiceImpl implements SysUserService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private BalanceLogMapper balanceLogMapper;

    @Autowired
    private SysMenuService sysMenuService;

    /** 令牌存储：token -> 用户ID，用于简单的登录状态管理 */
    public static final Map<String, Integer> TOKEN_MAP = new ConcurrentHashMap<>();

    /** 用户信息缓存：token -> 用户信息 */
    public static final Map<String, SysUser> USER_MAP = new ConcurrentHashMap<>();

    /**
     * 用户登录
     * 校验用户名密码，生成令牌，返回用户信息和菜单权限
     */
    @Override
    public Map<String, Object> login(String username, String password) {
        // 根据用户名查询用户
        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户名不存在");
        }
        // 校验密码（MD5加密后比较）
        String md5Password = DigestUtils.md5DigestAsHex(password.getBytes(StandardCharsets.UTF_8));
        if (!md5Password.equals(user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        // 校验用户状态
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new RuntimeException("该账号已被禁用");
        }
        // 生成简单令牌：MD5(用户名 + 当前时间戳)
        String token = DigestUtils.md5DigestAsHex(
                (username + System.currentTimeMillis()).getBytes(StandardCharsets.UTF_8));
        // 存储令牌与用户的映射关系
        TOKEN_MAP.put(token, user.getId());
        user.setPassword(null);
        user.setHasPayPassword(user.getPayPassword() != null);
        user.setPayPassword(null);
        USER_MAP.put(token, user);

        // 查询用户的菜单权限（树形结构）
        List<SysMenu> menus = sysMenuService.getMenusByRoleId(user.getRoleId());

        // 组装返回数据
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        result.put("menus", menus);
        return result;
    }

    /**
     * 用户注册
     * 检查用户名是否重复，对密码进行MD5加密后存入数据库
     */
    @Override
    public void register(SysUser user) {
        // 检查用户名是否已存在
        SysUser existUser = sysUserMapper.selectByUsername(user.getUsername());
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        // 对密码进行MD5加密
        user.setPassword(DigestUtils.md5DigestAsHex(
                user.getPassword().getBytes(StandardCharsets.UTF_8)));
        // 默认状态为启用
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        sysUserMapper.insert(user);
    }

    /**
     * 分页查询用户列表
     * 使用PageHelper实现分页
     */
    @Override
    public PageResult<SysUser> list(int pageNum, int pageSize, String keyword, Integer status, Integer roleId) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysUser> list = sysUserMapper.selectAll(keyword, status, roleId);
        list.forEach(u -> {
            u.setPassword(null);
            u.setHasPayPassword(u.getPayPassword() != null);
            u.setPayPassword(null);
        });
        PageInfo<SysUser> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /**
     * 根据ID查询用户详情
     */
    @Override
    public SysUser getById(Integer id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user != null) {
            user.setPassword(null);
            user.setHasPayPassword(user.getPayPassword() != null);
            user.setPayPassword(null);
        }
        return user;
    }

    /**
     * 新增用户
     * 对密码进行MD5加密
     */
    @Override
    public void save(SysUser user) {
        // 检查用户名是否已存在
        SysUser existUser = sysUserMapper.selectByUsername(user.getUsername());
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        // 对密码进行MD5加密
        if (user.getPassword() != null) {
            user.setPassword(DigestUtils.md5DigestAsHex(
                    user.getPassword().getBytes(StandardCharsets.UTF_8)));
        }
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        sysUserMapper.insert(user);
    }

    /**
     * 更新用户信息
     * 如果传入了新密码则加密更新
     */
    @Override
    public void update(SysUser user) {
        // 如果传入了密码则加密
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(DigestUtils.md5DigestAsHex(
                    user.getPassword().getBytes(StandardCharsets.UTF_8)));
        } else {
            user.setPassword(null);
        }
        sysUserMapper.update(user);
    }

    /**
     * 删除用户
     */
    @Override
    public void delete(Integer id) {
        sysUserMapper.delete(id);
    }

    /**
     * 修改密码
     * 校验旧密码后更新为新密码
     */
    @Override
    public void updatePassword(Integer id, String oldPassword, String newPassword) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        // 校验旧密码
        String md5OldPwd = DigestUtils.md5DigestAsHex(oldPassword.getBytes(StandardCharsets.UTF_8));
        if (!md5OldPwd.equals(user.getPassword())) {
            throw new RuntimeException("旧密码错误");
        }
        // 更新为新密码
        SysUser updateUser = new SysUser();
        updateUser.setId(id);
        updateUser.setPassword(DigestUtils.md5DigestAsHex(
                newPassword.getBytes(StandardCharsets.UTF_8)));
        sysUserMapper.update(updateUser);
    }

    /**
     * 更新用户头像路径
     */
    @Override
    public void updateAvatar(Integer id, String avatar) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setAvatar(avatar);
        sysUserMapper.update(user);
    }

    /**
     * 用户自助充值
     * 校验支付密码后增加余额，并记录流水
     */
    @Override
    @Transactional
    public void recharge(Integer userId, BigDecimal amount, String payPassword) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("充值金额必须大于0");
        }
        if (amount.compareTo(new BigDecimal("100000")) > 0) {
            throw new RuntimeException("单次充值不能超过100000元");
        }
        SysUser user = sysUserMapper.selectByIdForUpdate(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (user.getPayPassword() == null) {
            throw new RuntimeException("请先设置支付密码");
        }
        String md5PayPwd = DigestUtils.md5DigestAsHex(payPassword.getBytes(StandardCharsets.UTF_8));
        if (!md5PayPwd.equals(user.getPayPassword())) {
            throw new RuntimeException("支付密码错误");
        }
        sysUserMapper.updateBalance(userId, amount);
        BigDecimal newBalance = user.getBalance().add(amount);
        BalanceLog log = new BalanceLog();
        log.setUserId(userId);
        log.setType(1);
        log.setAmount(amount);
        log.setBalance(newBalance);
        log.setRemark("账户充值");
        balanceLogMapper.insert(log);
    }

    /**
     * 管理员给用户充值（无需支付密码）
     */
    @Override
    @Transactional
    public void adminRecharge(Integer userId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("充值金额必须大于0");
        }
        SysUser user = sysUserMapper.selectByIdForUpdate(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        sysUserMapper.updateBalance(userId, amount);
        BigDecimal newBalance = user.getBalance().add(amount);
        BalanceLog log = new BalanceLog();
        log.setUserId(userId);
        log.setType(1);
        log.setAmount(amount);
        log.setBalance(newBalance);
        log.setRemark("管理员充值");
        balanceLogMapper.insert(log);
    }

    /**
     * 设置或修改支付密码
     */
    @Override
    public void setPayPassword(Integer userId, String oldPayPassword, String newPayPassword) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (newPayPassword == null || newPayPassword.length() < 6) {
            throw new RuntimeException("支付密码长度不能少于6位");
        }
        if (user.getPayPassword() != null) {
            if (oldPayPassword == null || oldPayPassword.isEmpty()) {
                throw new RuntimeException("请输入原支付密码");
            }
            String md5OldPwd = DigestUtils.md5DigestAsHex(oldPayPassword.getBytes(StandardCharsets.UTF_8));
            if (!md5OldPwd.equals(user.getPayPassword())) {
                throw new RuntimeException("原支付密码错误");
            }
        }
        SysUser updateUser = new SysUser();
        updateUser.setId(userId);
        updateUser.setPayPassword(DigestUtils.md5DigestAsHex(newPayPassword.getBytes(StandardCharsets.UTF_8)));
        sysUserMapper.update(updateUser);
    }

    /**
     * 校验支付密码
     */
    @Override
    public void verifyPayPassword(Integer userId, String payPassword) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (user.getPayPassword() == null) {
            throw new RuntimeException("请先设置支付密码");
        }
        String md5PayPwd = DigestUtils.md5DigestAsHex(payPassword.getBytes(StandardCharsets.UTF_8));
        if (!md5PayPwd.equals(user.getPayPassword())) {
            throw new RuntimeException("支付密码错误");
        }
    }

    /**
     * 查询用户余额流水
     */
    @Override
    public PageResult<BalanceLog> getBalanceLogs(Integer userId, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<BalanceLog> list = balanceLogMapper.selectByUserId(userId);
        PageInfo<BalanceLog> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }
}
