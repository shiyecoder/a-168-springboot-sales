package com.fruitsales.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 系统用户实体类
 * 对应数据库 sys_user 表，存储系统中的用户信息
 */
@Data
public class SysUser {

    /** 用户ID，主键自增 */
    private Integer id;

    /** 用户名（登录账号） */
    private String username;

    /** 密码（MD5加密存储） */
    private String password;

    /** 真实姓名 */
    private String realName;

    /** 手机号码 */
    private String phone;

    /** 邮箱地址 */
    private String email;

    /** 头像路径 */
    private String avatar;

    /** 账户余额 */
    private BigDecimal balance;

    /** 支付密码（MD5加密存储） */
    private String payPassword;

    /** 是否已设置支付密码（非数据库字段，由程序填充） */
    private Boolean hasPayPassword;

    /** 角色ID，关联sys_role表 */
    private Integer roleId;

    /** 状态：0-禁用，1-启用 */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 角色名称（非数据库字段，关联查询获取） */
    private String roleName;

    /** 角色编码（非数据库字段，关联查询获取） */
    private String roleCode;
}
