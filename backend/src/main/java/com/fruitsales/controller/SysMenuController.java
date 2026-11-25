package com.fruitsales.controller;

import com.fruitsales.common.Result;
import com.fruitsales.entity.SysMenu;
import com.fruitsales.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统菜单控制器
 * 提供菜单的增删改查及树形结构查询接口
 */
@RestController
@RequestMapping("/api/menu")
public class SysMenuController {

    @Autowired
    private SysMenuService sysMenuService;

    /**
     * 查询所有菜单（树形结构）
     *
     * @return 树形菜单列表
     */
    @GetMapping("/list")
    public Result<List<SysMenu>> list() {
        List<SysMenu> menuTree = sysMenuService.list();
        return Result.success(menuTree);
    }

    /**
     * 根据角色ID查询菜单列表（树形结构）
     *
     * @param roleId 角色ID
     * @return 该角色拥有的树形菜单列表
     */
    @GetMapping("/role/{roleId}")
    public Result<List<SysMenu>> getMenusByRoleId(@PathVariable Integer roleId) {
        List<SysMenu> menus = sysMenuService.getMenusByRoleId(roleId);
        return Result.success(menus);
    }

    /**
     * 新增菜单
     *
     * @param menu 菜单信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> save(@RequestBody SysMenu menu) {
        sysMenuService.save(menu);
        return Result.success();
    }

    /**
     * 更新菜单信息
     *
     * @param menu 菜单信息
     * @return 操作结果
     */
    @PutMapping
    public Result<?> update(@RequestBody SysMenu menu) {
        sysMenuService.update(menu);
        return Result.success();
    }

    /**
     * 删除菜单
     *
     * @param id 菜单ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        try {
            sysMenuService.delete(id);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
