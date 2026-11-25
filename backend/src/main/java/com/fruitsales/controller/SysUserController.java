package com.fruitsales.controller;

import com.fruitsales.common.PageResult;
import com.fruitsales.common.Result;
import com.fruitsales.entity.BalanceLog;
import com.fruitsales.entity.SysUser;
import com.fruitsales.service.SysUserService;
import com.fruitsales.service.impl.SysUserServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 系统用户控制器
 * 提供用户登录、注册、增删改查等接口
 */
@RestController
@RequestMapping("/api/user")
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    /**
     * 用户登录接口
     * 验证用户名密码，返回令牌和用户信息
     *
     * @param user 包含username和password的用户对象
     * @return 登录结果（token、用户信息、菜单权限）
     */
    @PostMapping("/login")
    public Result<?> login(@RequestBody SysUser user) {
        try {
            Map<String, Object> data = sysUserService.login(user.getUsername(), user.getPassword());
            return Result.success(data);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 用户注册接口
     *
     * @param user 用户信息
     * @return 注册结果
     */
    @PostMapping("/register")
    public Result<?> register(@RequestBody SysUser user) {
        try {
            sysUserService.register(user);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 分页查询用户列表
     *
     * @param pageNum  当前页码，默认1
     * @param pageSize 每页大小，默认10
     * @param keyword  搜索关键词
     * @param status   用户状态
     * @param roleId   角色ID
     * @return 分页用户列表
     */
    @GetMapping("/list")
    public Result<PageResult<SysUser>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer roleId) {
        PageResult<SysUser> pageResult = sysUserService.list(pageNum, pageSize, keyword, status, roleId);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询用户详情
     *
     * @param id 用户ID
     * @return 用户信息
     */
    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable Integer id) {
        SysUser user = sysUserService.getById(id);
        return Result.success(user);
    }

    /**
     * 新增用户
     *
     * @param user 用户信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> save(@RequestBody SysUser user) {
        try {
            sysUserService.save(user);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新用户信息
     *
     * @param user 用户信息
     * @return 操作结果
     */
    @PutMapping
    public Result<?> update(@RequestBody SysUser user) {
        sysUserService.update(user);
        return Result.success();
    }

    /**
     * 删除用户
     *
     * @param id 用户ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        sysUserService.delete(id);
        return Result.success();
    }

    /**
     * 修改密码
     *
     * @param params 包含id、oldPassword、newPassword的参数
     * @return 操作结果
     */
    @PutMapping("/password")
    public Result<?> updatePassword(@RequestBody Map<String, String> params) {
        try {
            Integer id = Integer.parseInt(params.get("id"));
            String oldPassword = params.get("oldPassword");
            String newPassword = params.get("newPassword");
            sysUserService.updatePassword(id, oldPassword, newPassword);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新用户头像
     *
     * @param params 包含id和avatar路径的参数
     * @return 操作结果
     */
    @PutMapping("/avatar")
    public Result<?> updateAvatar(@RequestBody Map<String, String> params) {
        Integer id = Integer.parseInt(params.get("id"));
        String avatar = params.get("avatar");
        sysUserService.updateAvatar(id, avatar);
        return Result.success();
    }

    /**
     * 获取当前登录用户信息
     * 通过请求头中的token获取用户信息
     *
     * @param token 用户令牌
     * @return 当前用户信息
     */
    @GetMapping("/info")
    public Result<SysUser> getInfo(@RequestHeader(value = "token", required = false) String token) {
        if (token == null || !SysUserServiceImpl.TOKEN_MAP.containsKey(token)) {
            return Result.error(401, "未登录或登录已过期");
        }
        SysUser user = SysUserServiceImpl.USER_MAP.get(token);
        if (user != null) {
            user = sysUserService.getById(user.getId());
        }
        return Result.success(user);
    }

    /**
     * 用户自助充值
     */
    @PostMapping("/recharge")
    public Result<?> recharge(@RequestBody Map<String, String> params,
                              @RequestHeader(value = "token", required = false) String token) {
        try {
            SysUser user = SysUserServiceImpl.USER_MAP.get(token);
            if (user == null) {
                return Result.error(401, "未登录");
            }
            BigDecimal amount = new BigDecimal(params.get("amount"));
            String payPassword = params.get("payPassword");
            sysUserService.recharge(user.getId(), amount, payPassword);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 管理员给用户充值
     */
    @PostMapping("/adminRecharge")
    public Result<?> adminRecharge(@RequestBody Map<String, String> params) {
        try {
            Integer userId = Integer.parseInt(params.get("userId"));
            BigDecimal amount = new BigDecimal(params.get("amount"));
            sysUserService.adminRecharge(userId, amount);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 设置/修改支付密码
     */
    @PutMapping("/payPassword")
    public Result<?> setPayPassword(@RequestBody Map<String, String> params) {
        try {
            Integer id = Integer.parseInt(params.get("id"));
            String oldPayPassword = params.get("oldPayPassword");
            String newPayPassword = params.get("newPayPassword");
            sysUserService.setPayPassword(id, oldPayPassword, newPayPassword);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询余额流水
     */
    @GetMapping("/balanceLogs")
    public Result<PageResult<BalanceLog>> getBalanceLogs(
            @RequestHeader(value = "token", required = false) String token,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        SysUser user = SysUserServiceImpl.USER_MAP.get(token);
        if (user == null) {
            return Result.error(401, "未登录");
        }
        PageResult<BalanceLog> result = sysUserService.getBalanceLogs(user.getId(), pageNum, pageSize);
        return Result.success(result);
    }
}
