package com.fruitsales.service;

import java.util.List;

/**
 * 角色菜单关联服务接口
 * 定义角色与菜单关联相关的业务逻辑方法
 */
public interface SysRoleMenuService {

    /**
     * 为角色分配菜单权限
     * 先删除该角色原有的菜单权限，再批量插入新的菜单权限
     *
     * @param roleId  角色ID
     * @param menuIds 菜单ID列表
     */
    void assignMenus(Integer roleId, List<Integer> menuIds);

    /**
     * 根据角色ID获取菜单ID列表
     *
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    List<Integer> getMenuIdsByRoleId(Integer roleId);
}
