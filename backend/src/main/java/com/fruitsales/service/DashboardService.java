package com.fruitsales.service;

import com.fruitsales.entity.SysUser;

import java.util.List;
import java.util.Map;

/**
 * 仪表盘数据服务接口
 * 定义首页统计数据相关的业务逻辑方法。
 * <p>
 * 所有方法均根据当前登录用户的角色返回不同范围的数据：
 * 管理员（roleId=1）查看全平台数据；
 * 商家（roleId=2）仅查看自己的采购相关数据；
 * 供应商（roleId=3）仅查看自己的供货与商品相关数据。
 */
public interface DashboardService {

    /**
     * 获取顶部统计卡片数据（按角色返回不同口径）
     *
     * @param currentUser 当前登录用户
     * @return 统计卡片数据
     */
    Map<String, Object> getTodayStats(SysUser currentUser);

    /**
     * 获取金额趋势数据（管理员=平台销售额；商家=我的采购金额；供应商=我的供货金额）
     *
     * @param currentUser 当前登录用户
     * @return 月金额列表 {month, amount}
     */
    List<Map<String, Object>> getSalesAmountByMonth(SysUser currentUser);

    /**
     * 获取数量趋势数据（管理员=订单数；商家=我的采购单数；供应商=收到采购单数）
     *
     * @param currentUser 当前登录用户
     * @return 月数量列表 {month, count}
     */
    List<Map<String, Object>> getOrderCountByMonth(SysUser currentUser);

    /**
     * 获取占比数据（管理员=分类销售占比；商家=按供应商采购占比；供应商=我的商品分类占比）
     *
     * @param currentUser 当前登录用户
     * @return 占比列表 {name, value}
     */
    List<Map<String, Object>> getCategorySalesRatio(SysUser currentUser);

    /**
     * 获取库存/状态统计（管理员=全部库存预警；商家=采购单状态分布；供应商=我的商品库存预警）
     *
     * @param currentUser 当前登录用户
     * @return 图表数据 {labels, values}
     */
    Map<String, Object> getStockWarningStats(SysUser currentUser);

    /**
     * 获取采购金额趋势（仅管理员使用，全平台采购金额）
     *
     * @return 月采购金额列表
     */
    List<Map<String, Object>> getPurchaseAmountByMonth();

    /**
     * 获取用户增长趋势（仅管理员使用）
     *
     * @return 用户增长统计列表
     */
    List<Map<String, Object>> getUserGrowthByMonth();
}
