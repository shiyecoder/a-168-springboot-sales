package com.fruitsales.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 系统角色实体类
 * 对应数据库 sys_role 表，存储系统角色信息（如管理员、商户、供应商等）
 */
@Data
public class SysRole {

    /** 角色ID，主键自增 */
    private Integer id;

    /** 角色名称（如：管理员、商户、供应商） */
    private String roleName;

    /** 角色编码（如：admin、merchant、supplier） */
    private String roleCode;

    /** 角色描述 */
    private String description;

    /** 状态：0-禁用，1-启用 */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
}
