package com.fruitsales.service.impl;

import com.fruitsales.mapper.SysRoleMenuMapper;
import com.fruitsales.service.SysRoleMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 角色菜单关联服务实现类
 * 实现角色与菜单权限的分配管理
 */
@Service
public class SysRoleMenuServiceImpl implements SysRoleMenuService {

    @Autowired
    private SysRoleMenuMapper sysRoleMenuMapper;

    /**
     * 为角色分配菜单权限
     * 使用事务确保先删后插的操作原子性
     */
    @Override
    @Transactional
    public void assignMenus(Integer roleId, List<Integer> menuIds) {
        // 先删除该角色原有的所有菜单权限
        sysRoleMenuMapper.deleteByRoleId(roleId);
        // 如果有新的菜单ID，则批量插入
        if (menuIds != null && !menuIds.isEmpty()) {
            sysRoleMenuMapper.insertBatch(roleId, menuIds);
        }
    }

    /**
     * 根据角色ID获取已分配的菜单ID列表
     */
    @Override
    public List<Integer> getMenuIdsByRoleId(Integer roleId) {
        return sysRoleMenuMapper.selectByRoleId(roleId);
    }
}
