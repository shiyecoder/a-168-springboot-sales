package com.fruitsales.controller;

import com.fruitsales.common.PageResult;
import com.fruitsales.common.Result;
import com.fruitsales.entity.SysRole;
import com.fruitsales.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统角色控制器
 * 提供角色的增删改查接口
 */
@RestController
@RequestMapping("/api/role")
public class SysRoleController {

    @Autowired
    private SysRoleService sysRoleService;

    /**
     * 分页查询角色列表
     *
     * @param pageNum  当前页码，默认1
     * @param pageSize 每页大小，默认10
     * @param keyword  搜索关键词
     * @param status   角色状态
     * @return 分页角色列表
     */
    @GetMapping("/list")
    public Result<PageResult<SysRole>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        PageResult<SysRole> pageResult = sysRoleService.list(pageNum, pageSize, keyword, status);
        return Result.success(pageResult);
    }

    /**
     * 查询所有角色（不分页，用于下拉选择框）
     *
     * @return 全部角色列表
     */
    @GetMapping("/all")
    public Result<List<SysRole>> listAll() {
        List<SysRole> list = sysRoleService.listAll();
        return Result.success(list);
    }

    /**
     * 根据ID查询角色详情
     *
     * @param id 角色ID
     * @return 角色信息
     */
    @GetMapping("/{id}")
    public Result<SysRole> getById(@PathVariable Integer id) {
        SysRole role = sysRoleService.getById(id);
        return Result.success(role);
    }

    /**
     * 新增角色
     *
     * @param role 角色信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> save(@RequestBody SysRole role) {
        sysRoleService.save(role);
        return Result.success();
    }

    /**
     * 更新角色信息
     *
     * @param role 角色信息
     * @return 操作结果
     */
    @PutMapping
    public Result<?> update(@RequestBody SysRole role) {
        sysRoleService.update(role);
        return Result.success();
    }

    /**
     * 删除角色
     *
     * @param id 角色ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        try {
            sysRoleService.delete(id);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
