package com.fruitsales.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品实体类
 * 对应数据库 product 表，存储水果蔬菜的商品信息
 */
@Data
public class Product {

    /** 商品ID，主键自增 */
    private Integer id;

    /** 商品名称 */
    private String productName;

    /** 分类ID，关联product_category表 */
    private Integer categoryId;

    /** 供应商ID，关联sys_user表 */
    private Integer supplierId;

    /** 商品单价 */
    private BigDecimal price;

    /** 计量单位（如：斤、个、箱） */
    private String unit;

    /** 商品描述 */
    private String description;

    /** 商品图片路径 */
    private String image;

    /** 状态：0-下架，1-上架 */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 分类名称（非数据库字段，关联查询获取） */
    private String categoryName;

    /** 供应商名称（非数据库字段，关联查询获取） */
    private String supplierName;

    /** 库存数量（非数据库字段，关联查询获取） */
    private Integer stockQuantity;
}
