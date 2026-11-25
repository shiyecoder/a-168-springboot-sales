package com.fruitsales.mapper;

import com.fruitsales.entity.PurchaseOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 采购订单Mapper接口
 * 定义采购订单相关的数据库操作方法
 */
@Mapper
public interface PurchaseOrderMapper {

    /**
     * 查询所有采购订单（支持多条件过滤）
     *
     * @param keyword    搜索关键词（订单号模糊匹配）
     * @param merchantId 商户ID
     * @param supplierId 供应商ID
     * @param status     订单状态
     * @return 采购订单列表
     */
    List<PurchaseOrder> selectAll(@Param("keyword") String keyword,
                                  @Param("merchantId") Integer merchantId,
                                  @Param("supplierId") Integer supplierId,
                                  @Param("status") Integer status);

    /**
     * 根据ID查询采购订单
     *
     * @param id 采购单ID
     * @return 采购订单信息
     */
    PurchaseOrder selectById(@Param("id") Integer id);

    /**
     * 根据商户ID查询采购订单列表
     *
     * @param merchantId 商户ID
     * @return 采购订单列表
     */
    List<PurchaseOrder> selectByMerchantId(@Param("merchantId") Integer merchantId);

    /**
     * 根据供应商ID查询采购订单列表
     *
     * @param supplierId 供应商ID
     * @return 采购订单列表
     */
    List<PurchaseOrder> selectBySupplierId(@Param("supplierId") Integer supplierId);

    /**
     * 新增采购订单
     *
     * @param order 采购订单信息
     * @return 影响行数
     */
    int insert(PurchaseOrder order);

    /**
     * 更新采购订单
     *
     * @param order 采购订单信息
     * @return 影响行数
     */
    int update(PurchaseOrder order);

    /**
     * 删除采购订单
     *
     * @param id 采购单ID
     * @return 影响行数
     */
    int delete(@Param("id") Integer id);

    /**
     * 按月统计采购金额
     *
     * @return 每月采购金额统计
     */
    List<Map<String, Object>> sumByMonth();
}
