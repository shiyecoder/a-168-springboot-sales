package com.fruitsales.controller;

import com.fruitsales.common.PageResult;
import com.fruitsales.common.Result;
import com.fruitsales.entity.SalesOrder;
import com.fruitsales.service.SalesOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 销售订单控制器
 * 提供销售订单的增删改查及状态管理接口
 */
@RestController
@RequestMapping("/api/order")
public class SalesOrderController {

    @Autowired
    private SalesOrderService salesOrderService;

    /**
     * 分页查询销售订单列表
     *
     * @param pageNum  当前页码，默认1
     * @param pageSize 每页大小，默认10
     * @param keyword  搜索关键词
     * @param userId   用户ID
     * @param status   订单状态
     * @return 分页销售订单列表
     */
    @GetMapping("/list")
    public Result<PageResult<SalesOrder>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) Integer status) {
        PageResult<SalesOrder> pageResult = salesOrderService.list(pageNum, pageSize, keyword, userId, status);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询销售订单详情（包含订单明细）
     *
     * @param id 销售单ID
     * @return 销售订单信息（含明细）
     */
    @GetMapping("/{id}")
    public Result<SalesOrder> getById(@PathVariable Integer id) {
        SalesOrder order = salesOrderService.getById(id);
        return Result.success(order);
    }

    /**
     * 新增销售订单（包含订单明细）
     *
     * @param order 销售订单信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> save(@RequestBody SalesOrder order) {
        salesOrderService.save(order);
        return Result.success();
    }

    /**
     * 更新销售订单
     *
     * @param order 销售订单信息
     * @return 操作结果
     */
    @PutMapping
    public Result<?> update(@RequestBody SalesOrder order) {
        salesOrderService.update(order);
        return Result.success();
    }

    /**
     * 删除销售订单
     *
     * @param id 销售单ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        salesOrderService.delete(id);
        return Result.success();
    }

    /**
     * 更新销售订单状态
     * 当状态变为1（已支付）时，自动扣减库存
     *
     * @param params 包含id和status的参数
     * @return 操作结果
     */
    @PutMapping("/status")
    public Result<?> updateStatus(@RequestBody Map<String, Integer> params) {
        try {
            salesOrderService.updateStatus(params.get("id"), params.get("status"));
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 用户余额支付订单
     * 需要校验支付密码，从余额中扣款
     *
     * @param params 包含orderId和payPassword的参数
     * @return 操作结果
     */
    @PostMapping("/pay")
    public Result<?> payOrder(@RequestBody Map<String, String> params) {
        try {
            Integer orderId = Integer.parseInt(params.get("orderId"));
            String payPassword = params.get("payPassword");
            salesOrderService.payOrder(orderId, payPassword);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
