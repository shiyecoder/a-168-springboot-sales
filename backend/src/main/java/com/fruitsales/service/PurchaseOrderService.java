package com.fruitsales.service;

import com.fruitsales.common.PageResult;
import com.fruitsales.entity.PurchaseOrder;

/**
 * 采购订单服务接口
 * 定义采购订单相关的业务逻辑方法
 */
public interface PurchaseOrderService {

    /**
     * 分页查询采购订单列表
     *
     * @param pageNum    当前页码
     * @param pageSize   每页大小
     * @param keyword    搜索关键词
     * @param merchantId 商户ID
     * @param supplierId 供应商ID
     * @param status     订单状态
     * @return 分页结果
     */
    PageResult<PurchaseOrder> list(int pageNum, int pageSize, String keyword, Integer merchantId, Integer supplierId, Integer status);

    /**
     * 根据ID查询采购订单
     *
     * @param id 采购单ID
     * @return 采购订单信息
     */
    PurchaseOrder getById(Integer id);

    /**
     * 新增采购订单
     *
     * @param order 采购订单信息
     */
    void save(PurchaseOrder order);

    /**
     * 更新采购订单
     *
     * @param order 采购订单信息
     */
    void update(PurchaseOrder order);

    /**
     * 删除采购订单
     *
     * @param id 采购单ID
     */
    void delete(Integer id);

    /**
     * 更新采购订单状态
     * 当状态变为3（已入库）时，自动增加对应商品的库存数量
     *
     * @param id     采购单ID
     * @param status 新状态
     */
    void updateStatus(Integer id, Integer status);
}
