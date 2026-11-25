package com.fruitsales.entity;

import lombok.Data;

/**
 * 角色菜单关联实体类
 * 对应数据库 sys_role_menu 表，存储角色与菜单的多对多关系
 */
@Data
public class SysRoleMenu {

    /** 主键ID */
    private Integer id;

    /** 角色ID */
    private Integer roleId;

    /** 菜单ID */
    private Integer menuId;
}
