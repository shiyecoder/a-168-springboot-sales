package com.fruitsales.mapper;

import com.fruitsales.entity.SalesOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 销售订单Mapper接口
 * 定义销售订单相关的数据库操作方法
 */
@Mapper
public interface SalesOrderMapper {

    /**
     * 查询所有销售订单（支持多条件过滤）
     *
     * @param keyword 搜索关键词（订单号模糊匹配）
     * @param userId  用户ID
     * @param status  订单状态
     * @return 销售订单列表
     */
    List<SalesOrder> selectAll(@Param("keyword") String keyword,
                               @Param("userId") Integer userId,
                               @Param("status") Integer status);

    /**
     * 根据ID查询销售订单
     *
     * @param id 销售单ID
     * @return 销售订单信息
     */
    SalesOrder selectById(@Param("id") Integer id);

    /**
     * 根据用户ID查询销售订单列表
     *
     * @param userId 用户ID
     * @return 销售订单列表
     */
    List<SalesOrder> selectByUserId(@Param("userId") Integer userId);

    /**
     * 新增销售订单
     *
     * @param order 销售订单信息
     * @return 影响行数
     */
    int insert(SalesOrder order);

    /**
     * 更新销售订单
     *
     * @param order 销售订单信息
     * @return 影响行数
     */
    int update(SalesOrder order);

    /**
     * 删除销售订单
     *
     * @param id 销售单ID
     * @return 影响行数
     */
    int delete(@Param("id") Integer id);

    /**
     * 按月统计销售金额
     *
     * @return 每月销售金额统计
     */
    List<Map<String, Object>> sumByMonth();

    /**
     * 按月统计订单数量
     *
     * @return 每月订单数量统计
     */
    List<Map<String, Object>> countByMonth();

    /**
     * 按状态统计订单数量
     *
     * @return 各状态的订单数量
     */
    List<Map<String, Object>> countByStatus();

    /**
     * 查询超时未支付的订单
     *
     * @param minutes 超时分钟数
     * @return 超时未支付的订单列表
     */
    List<SalesOrder> selectExpiredUnpaid(@Param("minutes") int minutes);
}
