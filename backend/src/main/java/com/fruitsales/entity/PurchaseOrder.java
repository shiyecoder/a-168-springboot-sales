package com.fruitsales.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 采购订单实体类
 * 对应数据库 purchase_order 表，存储商品采购（进货）记录
 */
@Data
public class PurchaseOrder {

    /** 采购单ID，主键自增 */
    private Integer id;

    /** 采购单号（唯一） */
    private String orderNo;

    /** 商户ID（下单人），关联sys_user表 */
    private Integer merchantId;

    /** 供应商ID，关联sys_user表 */
    private Integer supplierId;

    /** 商品ID，关联product表 */
    private Integer productId;

    /** 采购数量 */
    private Integer quantity;

    /** 采购单价 */
    private BigDecimal unitPrice;

    /** 采购总金额 */
    private BigDecimal totalAmount;

    /** 状态：0-待审核，1-已审核，2-已发货，3-已入库，4-已取消 */
    private Integer status;

    /** 备注信息 */
    private String remark;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 商户名称（非数据库字段，关联查询获取） */
    private String merchantName;

    /** 供应商名称（非数据库字段，关联查询获取） */
    private String supplierName;

    /** 商品名称（非数据库字段，关联查询获取） */
    private String productName;
}
