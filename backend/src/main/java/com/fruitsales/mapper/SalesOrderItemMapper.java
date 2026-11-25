package com.fruitsales.mapper;

import com.fruitsales.entity.SalesOrderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 销售订单明细Mapper接口
 * 定义订单明细相关的数据库操作方法
 */
@Mapper
public interface SalesOrderItemMapper {

    /**
     * 根据订单ID查询订单明细列表
     *
     * @param orderId 订单ID
     * @return 订单明细列表
     */
    List<SalesOrderItem> selectByOrderId(@Param("orderId") Integer orderId);

    /**
     * 批量插入订单明细
     *
     * @param items 订单明细列表
     * @return 影响行数
     */
    int insertBatch(@Param("items") List<SalesOrderItem> items);

    /**
     * 根据订单ID删除所有明细
     *
     * @param orderId 订单ID
     * @return 影响行数
     */
    int deleteByOrderId(@Param("orderId") Integer orderId);
}
