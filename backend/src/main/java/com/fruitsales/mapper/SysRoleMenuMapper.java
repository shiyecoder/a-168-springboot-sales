package com.fruitsales.mapper;

import com.fruitsales.entity.SysRoleMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色菜单关联Mapper接口
 * 定义角色与菜单关联关系的数据库操作方法
 */
@Mapper
public interface SysRoleMenuMapper {

    /**
     * 批量插入角色菜单关联记录
     *
     * @param roleId  角色ID
     * @param menuIds 菜单ID列表
     * @return 影响行数
     */
    int insertBatch(@Param("roleId") Integer roleId, @Param("menuIds") List<Integer> menuIds);

    /**
     * 根据角色ID删除所有关联的菜单
     *
     * @param roleId 角色ID
     * @return 影响行数
     */
    int deleteByRoleId(@Param("roleId") Integer roleId);

    /**
     * 根据角色ID查询关联的菜单ID列表
     *
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    List<Integer> selectByRoleId(@Param("roleId") Integer roleId);
}
