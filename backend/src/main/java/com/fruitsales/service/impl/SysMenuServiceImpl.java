package com.fruitsales.service.impl;

import com.fruitsales.entity.SysMenu;
import com.fruitsales.mapper.SysMenuMapper;
import com.fruitsales.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统菜单服务实现类
 * 实现菜单的增删改查以及树形结构构建
 */
@Service
public class SysMenuServiceImpl implements SysMenuService {

    @Autowired
    private SysMenuMapper sysMenuMapper;

    /**
     * 查询所有菜单并构建树形结构
     */
    @Override
    public List<SysMenu> list() {
        List<SysMenu> allMenus = sysMenuMapper.selectAll();
        return buildMenuTree(allMenus);
    }

    /**
     * 根据角色ID查询菜单并构建树形结构
     */
    @Override
    public List<SysMenu> getMenusByRoleId(Integer roleId) {
        List<SysMenu> menus = sysMenuMapper.selectByRoleId(roleId);
        return buildMenuTree(menus);
    }

    /**
     * 新增菜单
     */
    @Override
    public void save(SysMenu menu) {
        if (menu.getParentId() == null) {
            menu.setParentId(0);
        }
        if (menu.getStatus() == null) {
            menu.setStatus(1);
        }
        if (menu.getVisible() == null) {
            menu.setVisible(1);
        }
        sysMenuMapper.insert(menu);
    }

    /**
     * 更新菜单信息
     */
    @Override
    public void update(SysMenu menu) {
        sysMenuMapper.update(menu);
    }

    /**
     * 删除菜单
     * 删除前检查是否有子菜单
     */
    @Override
    public void delete(Integer id) {
        List<SysMenu> children = sysMenuMapper.selectByParentId(id);
        if (children != null && !children.isEmpty()) {
            throw new RuntimeException("该菜单存在子菜单，无法删除");
        }
        sysMenuMapper.delete(id);
    }

    /**
     * 构建菜单树形结构
     * 将平铺的菜单列表转换为父子嵌套的树形结构
     *
     * @param allMenus 所有菜单的平铺列表
     * @return 树形结构的菜单列表
     */
    private List<SysMenu> buildMenuTree(List<SysMenu> allMenus) {
        // 找出所有顶级菜单（parentId为0或null）
        List<SysMenu> rootMenus = allMenus.stream()
                .filter(m -> m.getParentId() == null || m.getParentId() == 0)
                .collect(Collectors.toList());
        // 递归设置子菜单
        rootMenus.forEach(root -> root.setChildren(getChildren(root.getId(), allMenus)));
        return rootMenus;
    }

    /**
     * 递归获取子菜单
     *
     * @param parentId 父菜单ID
     * @param allMenus 所有菜单列表
     * @return 子菜单列表
     */
    private List<SysMenu> getChildren(Integer parentId, List<SysMenu> allMenus) {
        List<SysMenu> children = allMenus.stream()
                .filter(m -> parentId.equals(m.getParentId()))
                .collect(Collectors.toList());
        // 递归查找每个子菜单的下级菜单
        children.forEach(child -> child.setChildren(getChildren(child.getId(), allMenus)));
        return children;
    }
}
