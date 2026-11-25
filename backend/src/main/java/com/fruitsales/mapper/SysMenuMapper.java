package com.fruitsales.mapper;

import com.fruitsales.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统菜单Mapper接口
 * 定义菜单相关的数据库操作方法
 */
@Mapper
public interface SysMenuMapper {

    /**
     * 查询所有菜单
     *
     * @return 菜单列表
     */
    List<SysMenu> selectAll();

    /**
     * 根据角色ID查询菜单列表（通过角色菜单关联表）
     *
     * @param roleId 角色ID
     * @return 该角色拥有的菜单列表
     */
    List<SysMenu> selectByRoleId(@Param("roleId") Integer roleId);

    /**
     * 根据父菜单ID查询子菜单
     *
     * @param parentId 父菜单ID
     * @return 子菜单列表
     */
    List<SysMenu> selectByParentId(@Param("parentId") Integer parentId);

    /**
     * 新增菜单
     *
     * @param menu 菜单信息
     * @return 影响行数
     */
    int insert(SysMenu menu);

    /**
     * 更新菜单信息
     *
     * @param menu 菜单信息
     * @return 影响行数
     */
    int update(SysMenu menu);

    /**
     * 删除菜单
     *
     * @param id 菜单ID
     * @return 影响行数
     */
    int delete(@Param("id") Integer id);
}
