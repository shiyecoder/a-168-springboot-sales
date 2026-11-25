package com.fruitsales.mapper;

import com.fruitsales.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统角色Mapper接口
 * 定义角色相关的数据库操作方法
 */
@Mapper
public interface SysRoleMapper {

    /**
     * 查询所有角色
     *
     * @param keyword 搜索关键词（角色名称模糊匹配）
     * @param status  角色状态
     * @return 角色列表
     */
    List<SysRole> selectAll(@Param("keyword") String keyword, @Param("status") Integer status);

    /**
     * 根据ID查询角色
     *
     * @param id 角色ID
     * @return 角色信息
     */
    SysRole selectById(@Param("id") Integer id);

    /**
     * 新增角色
     *
     * @param role 角色信息
     * @return 影响行数
     */
    int insert(SysRole role);

    /**
     * 更新角色信息
     *
     * @param role 角色信息
     * @return 影响行数
     */
    int update(SysRole role);

    /**
     * 删除角色
     *
     * @param id 角色ID
     * @return 影响行数
     */
    int delete(@Param("id") Integer id);
}
