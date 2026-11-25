package com.fruitsales.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 系统菜单实体类
 * 对应数据库 sys_menu 表，存储系统菜单/权限信息
 */
@Data
public class SysMenu {

    /** 菜单ID，主键自增 */
    private Integer id;

    /** 菜单名称 */
    private String menuName;

    /** 父菜单ID，顶级菜单为0 */
    private Integer parentId;

    /** 路由路径 */
    private String path;

    /** 组件路径 */
    private String component;

    /** 图标 */
    private String icon;

    /** 排序号 */
    private Integer sortOrder;

    /** 菜单类型：0-目录，1-菜单，2-按钮 */
    private Integer menuType;

    /** 是否可见：0-隐藏，1-显示 */
    private Integer visible;

    /** 状态：0-禁用，1-启用 */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 子菜单列表（非数据库字段，用于构建树形结构） */
    private List<SysMenu> children;
}
