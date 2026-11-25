package com.fruitsales.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 销售订单实体类
 * 对应数据库 sales_order 表，存储商品销售记录
 */
@Data
public class SalesOrder {

    /** 销售单ID，主键自增 */
    private Integer id;

    /** 销售单号（唯一） */
    private String orderNo;

    /** 用户ID（买家），关联sys_user表 */
    private Integer userId;

    /** 订单总金额 */
    private BigDecimal totalAmount;

    /** 状态：0-待支付，1-已支付，2-已发货，3-已完成，4-已取消 */
    private Integer status;

    /** 收货地址 */
    private String address;

    /** 联系电话 */
    private String phone;

    /** 备注信息 */
    private String remark;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 是否已评价：0未评价 1已评价 */
    private Integer isReviewed;

    /** 用户名称（非数据库字段，关联查询获取） */
    private String userName;

    /** 订单明细列表（非数据库字段，用于存储订单中的商品明细） */
    private List<SalesOrderItem> items;
}
