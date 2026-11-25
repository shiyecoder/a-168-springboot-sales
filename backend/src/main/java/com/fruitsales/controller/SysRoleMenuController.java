package com.fruitsales.controller;

import com.fruitsales.common.Result;
import com.fruitsales.service.SysRoleMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 角色菜单关联控制器
 * 提供角色菜单权限分配和查询接口
 */
@RestController
@RequestMapping("/api/roleMenu")
public class SysRoleMenuController {

    @Autowired
    private SysRoleMenuService sysRoleMenuService;

    /**
     * 为角色分配菜单权限
     * 接收角色ID和菜单ID列表，重新分配该角色的菜单权限
     *
     * @param params 包含roleId和menuIds的参数
     * @return 操作结果
     */
    @PostMapping("/assign")
    public Result<?> assignMenus(@RequestBody Map<String, Object> params) {
        Integer roleId = (Integer) params.get("roleId");
        @SuppressWarnings("unchecked")
        List<Integer> menuIds = (List<Integer>) params.get("menuIds");
        sysRoleMenuService.assignMenus(roleId, menuIds);
        return Result.success();
    }

    /**
     * 根据角色ID获取已分配的菜单ID列表
     *
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    @GetMapping("/{roleId}")
    public Result<List<Integer>> getMenuIdsByRoleId(@PathVariable Integer roleId) {
        List<Integer> menuIds = sysRoleMenuService.getMenuIdsByRoleId(roleId);
        return Result.success(menuIds);
    }
}
