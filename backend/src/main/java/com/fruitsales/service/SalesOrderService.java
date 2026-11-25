package com.fruitsales.service;

import com.fruitsales.common.PageResult;
import com.fruitsales.entity.SalesOrder;

/**
 * 销售订单服务接口
 * 定义销售订单相关的业务逻辑方法
 */
public interface SalesOrderService {

    /**
     * 分页查询销售订单列表
     *
     * @param pageNum  当前页码
     * @param pageSize 每页大小
     * @param keyword  搜索关键词
     * @param userId   用户ID
     * @param status   订单状态
     * @return 分页结果
     */
    PageResult<SalesOrder> list(int pageNum, int pageSize, String keyword, Integer userId, Integer status);

    /**
     * 根据ID查询销售订单（包含订单明细）
     *
     * @param id 销售单ID
     * @return 销售订单信息（含明细）
     */
    SalesOrder getById(Integer id);

    /**
     * 新增销售订单（包含订单明细）
     *
     * @param order 销售订单信息
     */
    void save(SalesOrder order);

    /**
     * 更新销售订单
     *
     * @param order 销售订单信息
     */
    void update(SalesOrder order);

    /**
     * 删除销售订单
     *
     * @param id 销售单ID
     */
    void delete(Integer id);

    /**
     * 更新销售订单状态
     * 当状态变为1（已支付）时，自动扣减对应商品的库存数量
     *
     * @param id     销售单ID
     * @param status 新状态
     */
    void updateStatus(Integer id, Integer status);

    /**
     * 用户支付订单（余额支付）
     * 校验支付密码，扣减余额，扣减库存，记录流水
     *
     * @param orderId     订单ID
     * @param payPassword 支付密码
     */
    void payOrder(Integer orderId, String payPassword);
}
