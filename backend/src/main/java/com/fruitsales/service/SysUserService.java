package com.fruitsales.service;

import com.fruitsales.common.PageResult;
import com.fruitsales.entity.BalanceLog;
import com.fruitsales.entity.SysUser;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 系统用户服务接口
 * 定义用户相关的业务逻辑方法
 */
public interface SysUserService {

    /**
     * 用户登录
     *
     * @param username 用户名
     * @param password 密码
     * @return 登录结果（包含用户信息、令牌、菜单）
     */
    Map<String, Object> login(String username, String password);

    /**
     * 用户注册
     *
     * @param user 用户信息
     */
    void register(SysUser user);

    /**
     * 分页查询用户列表
     *
     * @param pageNum  当前页码
     * @param pageSize 每页大小
     * @param keyword  搜索关键词
     * @param status   用户状态
     * @param roleId   角色ID
     * @return 分页结果
     */
    PageResult<SysUser> list(int pageNum, int pageSize, String keyword, Integer status, Integer roleId);

    /**
     * 根据ID查询用户
     *
     * @param id 用户ID
     * @return 用户信息
     */
    SysUser getById(Integer id);

    /**
     * 新增用户
     *
     * @param user 用户信息
     */
    void save(SysUser user);

    /**
     * 更新用户信息
     *
     * @param user 用户信息
     */
    void update(SysUser user);

    /**
     * 删除用户
     *
     * @param id 用户ID
     */
    void delete(Integer id);

    /**
     * 修改密码
     *
     * @param id          用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     */
    void updatePassword(Integer id, String oldPassword, String newPassword);

    /**
     * 更新用户头像
     *
     * @param id     用户ID
     * @param avatar 头像路径
     */
    void updateAvatar(Integer id, String avatar);

    /**
     * 用户自助充值
     *
     * @param userId      用户ID
     * @param amount      充值金额
     * @param payPassword 支付密码
     */
    void recharge(Integer userId, BigDecimal amount, String payPassword);

    /**
     * 管理员给用户充值
     *
     * @param userId 用户ID
     * @param amount 充值金额
     */
    void adminRecharge(Integer userId, BigDecimal amount);

    /**
     * 设置或修改支付密码
     *
     * @param userId         用户ID
     * @param oldPayPassword 旧支付密码（首次设置时可为空）
     * @param newPayPassword 新支付密码
     */
    void setPayPassword(Integer userId, String oldPayPassword, String newPayPassword);

    /**
     * 校验支付密码
     *
     * @param userId      用户ID
     * @param payPassword 支付密码
     */
    void verifyPayPassword(Integer userId, String payPassword);

    /**
     * 查询用户余额流水
     *
     * @param userId   用户ID
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @return 分页余额流水
     */
    PageResult<BalanceLog> getBalanceLogs(Integer userId, int pageNum, int pageSize);
}
