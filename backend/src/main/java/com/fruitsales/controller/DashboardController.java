package com.fruitsales.controller;

import com.fruitsales.common.Result;
import com.fruitsales.entity.SysUser;
import com.fruitsales.service.DashboardService;
import com.fruitsales.service.impl.SysUserServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 仪表盘控制器
 * 提供首页统计数据展示的接口，包括销售统计、订单统计、库存预警等。
 * 所有统计数据均根据请求头 token 解析出的当前用户角色返回不同范围的数据：
 * 管理员查看全平台数据，商家/供应商仅查看各自相关数据。
 * 数据统一转换为前端图表需要的 {labels, values} 格式。
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    /**
     * 根据请求头 token 获取当前登录用户
     *
     * @param token 用户令牌
     * @return 当前用户，未登录或令牌无效时返回 null
     */
    private SysUser currentUser(String token) {
        if (token == null) {
            return null;
        }
        return SysUserServiceImpl.USER_MAP.get(token);
    }

    /**
     * 获取顶部统计卡片数据（按角色返回不同口径）
     *
     * @param token 用户令牌
     * @return 统计卡片数据
     */
    @GetMapping("/todayStats")
    public Result<Map<String, Object>> getTodayStats(
            @RequestHeader(value = "token", required = false) String token) {
        Map<String, Object> stats = dashboardService.getTodayStats(currentUser(token));
        return Result.success(stats);
    }

    /**
     * 获取金额趋势图表数据（管理员=销售额，商家=采购金额，供应商=供货金额）
     * 转换为 {labels: ["2025-10", ...], values: [1000, ...]} 格式
     */
    @GetMapping("/salesChart")
    public Result<Map<String, Object>> getSalesChart(
            @RequestHeader(value = "token", required = false) String token) {
        List<Map<String, Object>> rawData = dashboardService.getSalesAmountByMonth(currentUser(token));
        return Result.success(transformChartData(rawData, "month", "amount"));
    }

    /**
     * 获取数量趋势图表数据（管理员=订单数，商家/供应商=采购单数）
     * 转换为 {labels, values} 格式
     */
    @GetMapping("/orderChart")
    public Result<Map<String, Object>> getOrderChart(
            @RequestHeader(value = "token", required = false) String token) {
        List<Map<String, Object>> rawData = dashboardService.getOrderCountByMonth(currentUser(token));
        return Result.success(transformChartData(rawData, "month", "count"));
    }

    /**
     * 获取占比图表数据（管理员=分类销售占比，商家=供应商采购占比，供应商=商品分类占比）
     * 转换为饼图需要的 [{name, value}] 数组格式
     */
    @GetMapping("/categoryChart")
    public Result<List<Map<String, Object>>> getCategoryChart(
            @RequestHeader(value = "token", required = false) String token) {
        List<Map<String, Object>> rawData = dashboardService.getCategorySalesRatio(currentUser(token));
        // 转换为 [{name: "水果", value: 100}] 格式
        List<Map<String, Object>> pieData = rawData.stream().map(item -> {
            Map<String, Object> pieItem = new HashMap<>();
            pieItem.put("name", item.get("name") != null ? item.get("name") : item.get("category_name"));
            pieItem.put("value", item.get("value") != null ? item.get("value") : item.get("count"));
            return pieItem;
        }).collect(Collectors.toList());
        return Result.success(pieData);
    }

    /**
     * 获取库存/状态图表数据（管理员=全部库存预警，商家=采购单状态分布，供应商=自身商品库存预警）
     * 转换为 {labels, values} 格式
     */
    @GetMapping("/stockWarningChart")
    public Result<Map<String, Object>> getStockWarningChart(
            @RequestHeader(value = "token", required = false) String token) {
        Map<String, Object> rawData = dashboardService.getStockWarningStats(currentUser(token));
        return Result.success(rawData);
    }

    /**
     * 获取采购金额趋势图表数据（仅管理员使用，全平台采购金额）
     * 转换为 {labels, values} 格式
     */
    @GetMapping("/purchaseChart")
    public Result<Map<String, Object>> getPurchaseChart() {
        List<Map<String, Object>> rawData = dashboardService.getPurchaseAmountByMonth();
        return Result.success(transformChartData(rawData, "month", "amount"));
    }

    /**
     * 获取用户增长趋势图表数据（仅管理员使用）
     * 转换为 {labels, values} 格式
     */
    @GetMapping("/userGrowthChart")
    public Result<Map<String, Object>> getUserGrowthChart() {
        List<Map<String, Object>> rawData = dashboardService.getUserGrowthByMonth();
        return Result.success(transformChartData(rawData, "month", "count"));
    }

    /**
     * 将 [{key1: label, key2: value}] 格式的数据
     * 转换为前端图表需要的 {labels: [], values: []} 格式
     *
     * @param rawData   原始数据列表
     * @param labelKey  标签字段名
     * @param valueKey  数值字段名
     * @return 转换后的图表数据
     */
    private Map<String, Object> transformChartData(List<Map<String, Object>> rawData, String labelKey, String valueKey) {
        Map<String, Object> result = new HashMap<>();
        List<String> labels = new ArrayList<>();
        List<Object> values = new ArrayList<>();
        if (rawData != null) {
            for (Map<String, Object> item : rawData) {
                labels.add(String.valueOf(item.getOrDefault(labelKey, "")));
                values.add(item.getOrDefault(valueKey, 0));
            }
        }
        result.put("labels", labels);
        result.put("values", values);
        return result;
    }
}
