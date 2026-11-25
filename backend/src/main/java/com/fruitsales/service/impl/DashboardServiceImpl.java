package com.fruitsales.service.impl;

import com.fruitsales.entity.Product;
import com.fruitsales.entity.PurchaseOrder;
import com.fruitsales.entity.Stock;
import com.fruitsales.entity.SysUser;
import com.fruitsales.mapper.*;
import com.fruitsales.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 仪表盘数据服务实现类
 * 根据当前登录用户的角色返回不同范围的首页统计数据：
 * 管理员=全平台数据；商家=自身采购数据；供应商=自身供货与商品数据。
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    /** 角色ID：管理员 */
    private static final int ROLE_ADMIN = 1;
    /** 角色ID：商家 */
    private static final int ROLE_MERCHANT = 2;
    /** 角色ID：供应商 */
    private static final int ROLE_SUPPLIER = 3;

    /** 采购单状态名称（下标对应 status 值） */
    private static final String[] PURCHASE_STATUS_NAMES = {"待确认", "已确认", "发货中", "已入库", "已取消"};

    @Autowired
    private SalesOrderMapper salesOrderMapper;

    @Autowired
    private PurchaseOrderMapper purchaseOrderMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private StockMapper stockMapper;

    /**
     * 获取当前用户角色ID，为空时按管理员处理
     */
    private int roleOf(SysUser user) {
        if (user == null || user.getRoleId() == null) {
            return ROLE_ADMIN;
        }
        return user.getRoleId();
    }

    /**
     * 获取顶部统计卡片数据（按角色返回不同口径的指标）
     */
    @Override
    public Map<String, Object> getTodayStats(SysUser currentUser) {
        int role = roleOf(currentUser);
        Map<String, Object> stats = new HashMap<>();
        stats.put("role", role);

        if (role == ROLE_MERCHANT) {
            // 商家：我的采购单数、采购总金额、采购商品种类、待确认采购单
            List<PurchaseOrder> orders = purchaseOrderMapper.selectByMerchantId(currentUser.getId());
            double totalAmount = 0;
            int pending = 0;
            Set<Integer> productKinds = new HashSet<>();
            for (PurchaseOrder o : orders) {
                totalAmount += amount(o.getTotalAmount());
                if (o.getStatus() != null && o.getStatus() == 0) {
                    pending++;
                }
                if (o.getProductId() != null) {
                    productKinds.add(o.getProductId());
                }
            }
            stats.put("purchaseCount", orders.size());
            stats.put("purchaseAmount", String.format("%.2f", totalAmount));
            stats.put("purchaseProductKinds", productKinds.size());
            stats.put("pendingPurchase", pending);
        } else if (role == ROLE_SUPPLIER) {
            // 供应商：我的商品数、收到采购单数、供货总金额、库存预警数
            List<Product> products = productMapper.selectBySupplierId(currentUser.getId());
            List<PurchaseOrder> orders = purchaseOrderMapper.selectBySupplierId(currentUser.getId());
            double supplyAmount = 0;
            for (PurchaseOrder o : orders) {
                supplyAmount += amount(o.getTotalAmount());
            }
            stats.put("productCount", products.size());
            stats.put("supplyOrderCount", orders.size());
            stats.put("supplyAmount", String.format("%.2f", supplyAmount));
            stats.put("stockWarning", countSupplierStockWarning(currentUser.getId()));
        } else {
            // 管理员：全平台订单数、销售总额、商品总数、库存预警数
            List<Map<String, Object>> statusCounts = salesOrderMapper.countByStatus();
            int totalOrders = 0;
            for (Map<String, Object> sc : statusCounts) {
                Object countObj = sc.get("count");
                totalOrders += countObj != null ? ((Number) countObj).intValue() : 0;
            }
            stats.put("todayOrders", totalOrders);

            List<?> products = productMapper.selectAll(null, null, null, null);
            stats.put("totalProducts", products.size());

            stats.put("stockWarning", stockMapper.selectWarning().size());

            double totalSales = 0;
            for (Map<String, Object> item : salesOrderMapper.sumByMonth()) {
                Object amountObj = item.get("amount");
                if (amountObj != null) {
                    totalSales += ((Number) amountObj).doubleValue();
                }
            }
            stats.put("todaySales", String.format("%.2f", totalSales));
        }
        return stats;
    }

    /**
     * 金额趋势：管理员=平台销售额；商家=我的采购金额；供应商=我的供货金额
     */
    @Override
    public List<Map<String, Object>> getSalesAmountByMonth(SysUser currentUser) {
        int role = roleOf(currentUser);
        if (role == ROLE_MERCHANT) {
            return sumAmountByMonth(purchaseOrderMapper.selectByMerchantId(currentUser.getId()));
        } else if (role == ROLE_SUPPLIER) {
            return sumAmountByMonth(purchaseOrderMapper.selectBySupplierId(currentUser.getId()));
        }
        return salesOrderMapper.sumByMonth();
    }

    /**
     * 数量趋势：管理员=订单数；商家=我的采购单数；供应商=收到采购单数
     */
    @Override
    public List<Map<String, Object>> getOrderCountByMonth(SysUser currentUser) {
        int role = roleOf(currentUser);
        if (role == ROLE_MERCHANT) {
            return countByMonth(purchaseOrderMapper.selectByMerchantId(currentUser.getId()));
        } else if (role == ROLE_SUPPLIER) {
            return countByMonth(purchaseOrderMapper.selectBySupplierId(currentUser.getId()));
        }
        return salesOrderMapper.countByMonth();
    }

    /**
     * 占比：管理员=分类销售占比；商家=按供应商采购金额占比；供应商=我的商品分类占比
     */
    @Override
    public List<Map<String, Object>> getCategorySalesRatio(SysUser currentUser) {
        int role = roleOf(currentUser);
        if (role == ROLE_MERCHANT) {
            // 按供应商汇总采购金额
            List<PurchaseOrder> orders = purchaseOrderMapper.selectByMerchantId(currentUser.getId());
            Map<String, Double> map = new LinkedHashMap<>();
            for (PurchaseOrder o : orders) {
                String name = o.getSupplierName() != null ? o.getSupplierName() : "供应商" + o.getSupplierId();
                map.merge(name, amount(o.getTotalAmount()), Double::sum);
            }
            return toPieData(map);
        } else if (role == ROLE_SUPPLIER) {
            // 按分类汇总我的商品数量
            List<Product> products = productMapper.selectBySupplierId(currentUser.getId());
            Map<String, Double> map = new LinkedHashMap<>();
            for (Product p : products) {
                String name = p.getCategoryName() != null ? p.getCategoryName() : "未分类";
                map.merge(name, 1.0, Double::sum);
            }
            return toPieData(map);
        }
        return productMapper.countByCategory();
    }

    /**
     * 库存/状态统计：管理员=全部库存预警；商家=采购单状态分布；供应商=我的商品库存预警
     */
    @Override
    public Map<String, Object> getStockWarningStats(SysUser currentUser) {
        int role = roleOf(currentUser);
        if (role == ROLE_MERCHANT) {
            // 采购单状态分布
            List<PurchaseOrder> orders = purchaseOrderMapper.selectByMerchantId(currentUser.getId());
            int[] counts = new int[PURCHASE_STATUS_NAMES.length];
            for (PurchaseOrder o : orders) {
                int s = o.getStatus() != null ? o.getStatus() : 0;
                if (s >= 0 && s < counts.length) {
                    counts[s]++;
                }
            }
            List<String> labels = new ArrayList<>();
            List<Integer> values = new ArrayList<>();
            for (int i = 0; i < PURCHASE_STATUS_NAMES.length; i++) {
                labels.add(PURCHASE_STATUS_NAMES[i]);
                values.add(counts[i]);
            }
            Map<String, Object> result = new HashMap<>();
            result.put("labels", labels);
            result.put("values", values);
            return result;
        }

        // 管理员=全部预警；供应商=仅自己商品的预警
        List<Stock> warningList = stockMapper.selectWarning();
        Set<Integer> supplierProductIds = null;
        if (role == ROLE_SUPPLIER) {
            supplierProductIds = supplierProductIds(currentUser.getId());
        }
        List<String> labels = new ArrayList<>();
        List<Integer> values = new ArrayList<>();
        for (Stock stock : warningList) {
            if (supplierProductIds != null && !supplierProductIds.contains(stock.getProductId())) {
                continue;
            }
            labels.add(stock.getProductName() != null ? stock.getProductName() : "商品" + stock.getProductId());
            values.add(stock.getQuantity());
        }
        Map<String, Object> result = new HashMap<>();
        result.put("labels", labels);
        result.put("values", values);
        return result;
    }

    /**
     * 获取按月统计的采购金额（仅管理员，全平台）
     */
    @Override
    public List<Map<String, Object>> getPurchaseAmountByMonth() {
        return purchaseOrderMapper.sumByMonth();
    }

    /**
     * 获取用户增长趋势（仅管理员）
     */
    @Override
    public List<Map<String, Object>> getUserGrowthByMonth() {
        return salesOrderMapper.countByMonth();
    }

    // ==================== 辅助方法 ====================

    /**
     * 安全地将 BigDecimal 金额转为 double
     */
    private double amount(BigDecimal value) {
        return value != null ? value.doubleValue() : 0;
    }

    /**
     * 统计供应商自己商品的库存预警数量
     */
    private int countSupplierStockWarning(Integer supplierId) {
        Set<Integer> ids = supplierProductIds(supplierId);
        int count = 0;
        for (Stock stock : stockMapper.selectWarning()) {
            if (ids.contains(stock.getProductId())) {
                count++;
            }
        }
        return count;
    }

    /**
     * 获取供应商名下所有商品ID集合
     */
    private Set<Integer> supplierProductIds(Integer supplierId) {
        Set<Integer> ids = new HashSet<>();
        for (Product p : productMapper.selectBySupplierId(supplierId)) {
            ids.add(p.getId());
        }
        return ids;
    }

    /**
     * 按月（yyyy-MM）汇总采购单金额
     */
    private List<Map<String, Object>> sumAmountByMonth(List<PurchaseOrder> orders) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
        Map<String, Double> map = new TreeMap<>();
        for (PurchaseOrder o : orders) {
            if (o.getCreateTime() == null) {
                continue;
            }
            String month = sdf.format(o.getCreateTime());
            map.merge(month, amount(o.getTotalAmount()), Double::sum);
        }
        List<Map<String, Object>> list = new ArrayList<>();
        for (Map.Entry<String, Double> e : map.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("month", e.getKey());
            item.put("amount", e.getValue());
            list.add(item);
        }
        return list;
    }

    /**
     * 按月（yyyy-MM）统计采购单数量
     */
    private List<Map<String, Object>> countByMonth(List<PurchaseOrder> orders) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
        Map<String, Integer> map = new TreeMap<>();
        for (PurchaseOrder o : orders) {
            if (o.getCreateTime() == null) {
                continue;
            }
            String month = sdf.format(o.getCreateTime());
            map.merge(month, 1, Integer::sum);
        }
        List<Map<String, Object>> list = new ArrayList<>();
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("month", e.getKey());
            item.put("count", e.getValue());
            list.add(item);
        }
        return list;
    }

    /**
     * 将 {名称: 数值} 转换为饼图所需的 [{name, value}] 列表
     */
    private List<Map<String, Object>> toPieData(Map<String, Double> map) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Map.Entry<String, Double> e : map.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", e.getKey());
            item.put("value", e.getValue());
            list.add(item);
        }
        return list;
    }
}
