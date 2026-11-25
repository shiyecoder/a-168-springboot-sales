package com.fruitsales.service;

import com.fruitsales.entity.SysMenu;

import java.util.List;

/**
 * 系统菜单服务接口
 * 定义菜单相关的业务逻辑方法
 */
public interface SysMenuService {

    /**
     * 查询所有菜单（树形结构）
     *
     * @return 树形菜单列表
     */
    List<SysMenu> list();

    /**
     * 根据角色ID获取菜单（树形结构）
     *
     * @param roleId 角色ID
     * @return 该角色拥有的树形菜单列表
     */
    List<SysMenu> getMenusByRoleId(Integer roleId);

    /**
     * 新增菜单
     *
     * @param menu 菜单信息
     */
    void save(SysMenu menu);

    /**
     * 更新菜单
     *
     * @param menu 菜单信息
     */
    void update(SysMenu menu);

    /**
     * 删除菜单
     *
     * @param id 菜单ID
     */
    void delete(Integer id);
}
