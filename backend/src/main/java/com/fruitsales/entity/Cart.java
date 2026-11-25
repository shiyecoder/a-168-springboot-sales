package com.fruitsales.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 购物车实体类
 * 对应数据库 cart 表，存储用户的购物车信息
 */
@Data
public class Cart {

    /** 购物车ID，主键自增 */
    private Integer id;

    /** 用户ID，关联sys_user表 */
    private Integer userId;

    /** 商品ID，关联product表 */
    private Integer productId;

    /** 商品数量 */
    private Integer quantity;

    /** 是否选中：0-未选中，1-选中 */
    private Integer checked;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 商品名称（非数据库字段，关联查询获取） */
    private String productName;

    /** 商品单价（非数据库字段，关联查询获取） */
    private BigDecimal price;

    /** 计量单位（非数据库字段，关联查询获取） */
    private String unit;

    /** 商品图片（非数据库字段，关联查询获取） */
    private String image;

    /** 商品状态：0-下架，1-上架（非数据库字段，关联查询获取） */
    private Integer productStatus;

    /** 库存数量（非数据库字段，关联查询获取） */
    private Integer stockQuantity;
}
