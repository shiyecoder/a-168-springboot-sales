package com.fruitsales.service.impl;

import com.fruitsales.common.PageResult;
import com.fruitsales.entity.Product;
import com.fruitsales.entity.PurchaseOrder;
import com.fruitsales.mapper.ProductMapper;
import com.fruitsales.mapper.PurchaseOrderMapper;
import com.fruitsales.service.PurchaseOrderService;
import com.fruitsales.service.StockService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 采购订单服务实现类
 * 实现采购订单的增删改查及状态管理业务逻辑
 */
@Service
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

    @Autowired
    private PurchaseOrderMapper purchaseOrderMapper;

    @Autowired
    private StockService stockService;

    @Autowired
    private ProductMapper productMapper;

    /**
     * 分页查询采购订单列表
     */
    @Override
    public PageResult<PurchaseOrder> list(int pageNum, int pageSize, String keyword, Integer merchantId, Integer supplierId, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<PurchaseOrder> list = purchaseOrderMapper.selectAll(keyword, merchantId, supplierId, status);
        PageInfo<PurchaseOrder> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /**
     * 根据ID查询采购订单详情
     */
    @Override
    public PurchaseOrder getById(Integer id) {
        return purchaseOrderMapper.selectById(id);
    }

    /**
     * 新增采购订单
     * 自动生成采购单号（PO + 时间戳 + 随机数）
     */
    @Override
    public void save(PurchaseOrder order) {
        // 生成采购单号
        String orderNo = "PO" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date())
                + (int) (Math.random() * 1000);
        order.setOrderNo(orderNo);
        if (order.getStatus() == null) {
            order.setStatus(0);
        }
        purchaseOrderMapper.insert(order);
    }

    /**
     * 更新采购订单信息
     */
    @Override
    public void update(PurchaseOrder order) {
        purchaseOrderMapper.update(order);
    }

    /**
     * 删除采购订单
     */
    @Override
    public void delete(Integer id) {
        purchaseOrderMapper.delete(id);
    }

    /**
     * 更新采购订单状态
     * 当状态变为3（已入库）时，自动将采购的商品数量加入库存
     * 包含幂等性保护，防止重复入库导致库存多次增加
     */
    @Override
    @Transactional
    public void updateStatus(Integer id, Integer status) {
        PurchaseOrder order = purchaseOrderMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("采购订单不存在");
        }
        // 幂等性保护：如果当前状态与目标状态相同，直接返回
        if (order.getStatus().equals(status)) {
            return;
        }
        // 当状态变为"已入库"时，增加库存（仅从运输中2→已入库3才增加）
        if (status == 3 && order.getStatus() == 2) {
            stockService.updateQuantity(order.getProductId(), order.getQuantity());
            // 入库后，如果商品当前是下架状态，自动上架
            Product product = productMapper.selectById(order.getProductId());
            if (product != null && product.getStatus() != null && product.getStatus() == 0) {
                Product updateProduct = new Product();
                updateProduct.setId(product.getId());
                updateProduct.setStatus(1);
                productMapper.update(updateProduct);
            }
        }
        // 更新订单状态
        PurchaseOrder updateOrder = new PurchaseOrder();
        updateOrder.setId(id);
        updateOrder.setStatus(status);
        purchaseOrderMapper.update(updateOrder);
    }
}
