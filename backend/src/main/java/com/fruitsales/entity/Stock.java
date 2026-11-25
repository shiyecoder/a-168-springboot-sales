package com.fruitsales.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 库存实体类
 * 对应数据库 stock 表，存储商品的库存信息
 */
@Data
public class Stock {

    /** 库存ID，主键自增 */
    private Integer id;

    /** 商品ID，关联product表 */
    private Integer productId;

    /** 库存数量 */
    private Integer quantity;

    /** 库存预警阈值，低于此值触发预警 */
    private Integer warningThreshold;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 商品名称（非数据库字段，关联查询获取） */
    private String productName;

    /** 分类名称（非数据库字段，关联查询获取） */
    private String categoryName;
}
