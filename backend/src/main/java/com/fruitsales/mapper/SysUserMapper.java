package com.fruitsales.mapper;

import com.fruitsales.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 系统用户Mapper接口
 * 定义用户相关的数据库操作方法
 */
@Mapper
public interface SysUserMapper {

    /**
     * 查询所有用户（支持条件过滤）
     *
     * @param keyword 搜索关键词（用户名/真实姓名/手机号模糊匹配）
     * @param status  用户状态
     * @param roleId  角色ID
     * @return 用户列表
     */
    List<SysUser> selectAll(@Param("keyword") String keyword,
                            @Param("status") Integer status,
                            @Param("roleId") Integer roleId);

    /**
     * 根据ID查询用户
     *
     * @param id 用户ID
     * @return 用户信息
     */
    SysUser selectById(@Param("id") Integer id);

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户信息
     */
    SysUser selectByUsername(@Param("username") String username);

    /**
     * 新增用户
     *
     * @param user 用户信息
     * @return 影响行数
     */
    int insert(SysUser user);

    /**
     * 更新用户信息
     *
     * @param user 用户信息
     * @return 影响行数
     */
    int update(SysUser user);

    /**
     * 删除用户
     *
     * @param id 用户ID
     * @return 影响行数
     */
    int delete(@Param("id") Integer id);

    /**
     * 根据角色ID查询用户列表
     *
     * @param roleId 角色ID
     * @return 用户列表
     */
    List<SysUser> selectByRoleId(@Param("roleId") Integer roleId);

    /**
     * 统计指定角色的用户数量
     *
     * @param roleId 角色ID
     * @return 用户数量
     */
    int countByRole(@Param("roleId") Integer roleId);

    /**
     * 原子性更新用户余额（使用 balance = balance + amount 避免并发问题）
     *
     * @param id     用户ID
     * @param amount 变动金额（正数为充值，负数为扣减）
     * @return 影响行数
     */
    int updateBalance(@Param("id") Integer id, @Param("amount") BigDecimal amount);

    /**
     * 使用悲观锁查询用户（SELECT ... FOR UPDATE），用于支付等需要保证并发安全的场景
     *
     * @param id 用户ID
     * @return 用户信息
     */
    SysUser selectByIdForUpdate(@Param("id") Integer id);
}
