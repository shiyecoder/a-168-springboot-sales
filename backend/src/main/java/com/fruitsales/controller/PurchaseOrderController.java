package com.fruitsales.controller;

import com.fruitsales.common.PageResult;
import com.fruitsales.common.Result;
import com.fruitsales.entity.PurchaseOrder;
import com.fruitsales.service.PurchaseOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 采购订单控制器
 * 提供采购订单的增删改查及状态管理接口
 */
@RestController
@RequestMapping("/api/purchase")
public class PurchaseOrderController {

    @Autowired
    private PurchaseOrderService purchaseOrderService;

    /**
     * 分页查询采购订单列表
     *
     * @param pageNum    当前页码，默认1
     * @param pageSize   每页大小，默认10
     * @param keyword    搜索关键词
     * @param merchantId 商户ID
     * @param supplierId 供应商ID
     * @param status     订单状态
     * @return 分页采购订单列表
     */
    @GetMapping("/list")
    public Result<PageResult<PurchaseOrder>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer merchantId,
            @RequestParam(required = false) Integer supplierId,
            @RequestParam(required = false) Integer status) {
        PageResult<PurchaseOrder> pageResult = purchaseOrderService.list(pageNum, pageSize, keyword, merchantId, supplierId, status);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询采购订单详情
     *
     * @param id 采购单ID
     * @return 采购订单信息
     */
    @GetMapping("/{id}")
    public Result<PurchaseOrder> getById(@PathVariable Integer id) {
        PurchaseOrder order = purchaseOrderService.getById(id);
        return Result.success(order);
    }

    /**
     * 新增采购订单
     *
     * @param order 采购订单信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> save(@RequestBody PurchaseOrder order) {
        purchaseOrderService.save(order);
        return Result.success();
    }

    /**
     * 更新采购订单
     *
     * @param order 采购订单信息
     * @return 操作结果
     */
    @PutMapping
    public Result<?> update(@RequestBody PurchaseOrder order) {
        purchaseOrderService.update(order);
        return Result.success();
    }

    /**
     * 删除采购订单
     *
     * @param id 采购单ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        purchaseOrderService.delete(id);
        return Result.success();
    }

    /**
     * 更新采购订单状态
     * 当状态变为3（已入库）时，自动增加库存
     *
     * @param params 包含id和status的参数
     * @return 操作结果
     */
    @PutMapping("/status")
    public Result<?> updateStatus(@RequestBody Map<String, Integer> params) {
        try {
            purchaseOrderService.updateStatus(params.get("id"), params.get("status"));
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
