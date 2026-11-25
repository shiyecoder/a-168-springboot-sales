package com.fruitsales.service.impl;

import com.fruitsales.common.PageResult;
import com.fruitsales.entity.SysRole;
import com.fruitsales.mapper.SysRoleMapper;
import com.fruitsales.mapper.SysUserMapper;
import com.fruitsales.service.SysRoleService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 系统角色服务实现类
 * 实现角色的增删改查等业务逻辑
 */
@Service
public class SysRoleServiceImpl implements SysRoleService {

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * 分页查询角色列表
     */
    @Override
    public PageResult<SysRole> list(int pageNum, int pageSize, String keyword, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysRole> list = sysRoleMapper.selectAll(keyword, status);
        PageInfo<SysRole> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /**
     * 查询所有角色（不分页）
     */
    @Override
    public List<SysRole> listAll() {
        return sysRoleMapper.selectAll(null, null);
    }

    /**
     * 根据ID查询角色详情
     */
    @Override
    public SysRole getById(Integer id) {
        return sysRoleMapper.selectById(id);
    }

    /**
     * 新增角色
     */
    @Override
    public void save(SysRole role) {
        if (role.getStatus() == null) {
            role.setStatus(1);
        }
        sysRoleMapper.insert(role);
    }

    /**
     * 更新角色信息
     */
    @Override
    public void update(SysRole role) {
        sysRoleMapper.update(role);
    }

    /**
     * 删除角色
     * 删除前检查是否有用户关联该角色
     */
    @Override
    public void delete(Integer id) {
        int count = sysUserMapper.countByRole(id);
        if (count > 0) {
            throw new RuntimeException("该角色下存在用户，无法删除");
        }
        sysRoleMapper.delete(id);
    }
}
