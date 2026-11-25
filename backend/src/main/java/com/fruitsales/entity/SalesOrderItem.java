package com.fruitsales.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 销售订单明细实体类
 * 对应数据库 sales_order_item 表，存储订单中每个商品的明细信息
 */
@Data
public class SalesOrderItem {

    /** 明细ID，主键自增 */
    private Integer id;

    /** 所属订单ID，关联sales_order表 */
    private Integer orderId;

    /** 商品ID，关联product表 */
    private Integer productId;

    /** 商品名称（冗余存储，避免关联查询） */
    private String productName;

    /** 商品单价（下单时的价格快照） */
    private BigDecimal price;

    /** 购买数量 */
    private Integer quantity;

    /** 小计金额（单价 × 数量） */
    private BigDecimal subtotal;
}
