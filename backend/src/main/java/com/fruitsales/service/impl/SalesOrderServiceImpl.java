package com.fruitsales.service.impl;

import com.fruitsales.common.PageResult;
import com.fruitsales.entity.BalanceLog;
import com.fruitsales.entity.SalesOrder;
import com.fruitsales.entity.SalesOrderItem;
import com.fruitsales.entity.SysUser;
import com.fruitsales.mapper.BalanceLogMapper;
import com.fruitsales.mapper.SalesOrderItemMapper;
import com.fruitsales.mapper.SalesOrderMapper;
import com.fruitsales.mapper.StockMapper;
import com.fruitsales.mapper.SysUserMapper;
import com.fruitsales.entity.Stock;
import com.fruitsales.service.SalesOrderService;
import com.fruitsales.service.StockService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 销售订单服务实现类
 * 实现销售订单的增删改查及状态管理业务逻辑
 */
@Service
public class SalesOrderServiceImpl implements SalesOrderService {

    @Autowired
    private SalesOrderMapper salesOrderMapper;

    @Autowired
    private SalesOrderItemMapper salesOrderItemMapper;

    @Autowired
    private StockService stockService;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private BalanceLogMapper balanceLogMapper;

    @Autowired
    private StockMapper stockMapper;

    /**
     * 分页查询销售订单列表
     */
    @Override
    public PageResult<SalesOrder> list(int pageNum, int pageSize, String keyword, Integer userId, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<SalesOrder> list = salesOrderMapper.selectAll(keyword, userId, status);
        PageInfo<SalesOrder> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /**
     * 根据ID查询销售订单详情（包含订单明细）
     */
    @Override
    public SalesOrder getById(Integer id) {
        SalesOrder order = salesOrderMapper.selectById(id);
        if (order != null) {
            // 查询并设置订单明细
            List<SalesOrderItem> items = salesOrderItemMapper.selectByOrderId(id);
            order.setItems(items);
        }
        return order;
    }

    /**
     * 新增销售订单
     * 自动生成销售单号，同时批量保存订单明细
     */
    @Override
    @Transactional
    public void save(SalesOrder order) {
        // 下单前校验库存是否充足
        if (order.getItems() != null && !order.getItems().isEmpty()) {
            for (SalesOrderItem item : order.getItems()) {
                Stock stock = stockMapper.selectByProductId(item.getProductId());
                int available = (stock == null) ? 0 : stock.getQuantity();
                if (item.getQuantity() > available) {
                    throw new RuntimeException("商品[" + item.getProductName() + "]库存不足，当前库存：" + available);
                }
            }
        }
        // 生成销售单号
        String orderNo = "SO" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date())
                + (int) (Math.random() * 1000);
        order.setOrderNo(orderNo);
        if (order.getStatus() == null) {
            order.setStatus(0);
        }
        // 保存订单主表
        salesOrderMapper.insert(order);

        // 保存订单明细
        if (order.getItems() != null && !order.getItems().isEmpty()) {
            // 设置每个明细的订单ID
            order.getItems().forEach(item -> item.setOrderId(order.getId()));
            salesOrderItemMapper.insertBatch(order.getItems());
        }
    }

    /**
     * 更新销售订单
     */
    @Override
    @Transactional
    public void update(SalesOrder order) {
        salesOrderMapper.update(order);
        // 如果有明细数据，先删除旧明细再重新插入
        if (order.getItems() != null) {
            salesOrderItemMapper.deleteByOrderId(order.getId());
            if (!order.getItems().isEmpty()) {
                order.getItems().forEach(item -> item.setOrderId(order.getId()));
                salesOrderItemMapper.insertBatch(order.getItems());
            }
        }
    }

    /**
     * 删除销售订单
     * 同时删除关联的订单明细
     */
    @Override
    @Transactional
    public void delete(Integer id) {
        salesOrderItemMapper.deleteByOrderId(id);
        salesOrderMapper.delete(id);
    }

    /**
     * 更新销售订单状态
     * 状态变更逻辑：
     * - 0→4 (取消未支付订单): 无需退款
     * - 1→2 (发货): 仅管理员操作
     * - 1→4 (取消已支付订单): 退还余额 + 恢复库存
     * - 1→5 (退款): 退还余额 + 恢复库存
     * - 2→3 (确认完成): 正常流转
     * - 2→4 (取消运输中订单): 退还余额 + 恢复库存
     */
    @Override
    @Transactional
    public void updateStatus(Integer id, Integer status) {
        SalesOrder order = salesOrderMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("销售订单不存在");
        }
        if (order.getStatus().equals(status)) {
            return;
        }
        int oldStatus = order.getStatus();
        boolean needRefund = false;
        // 已支付后的取消、退款、运输中取消，都需要退还余额 + 恢复库存
        if ((status == 4 || status == 5) && (oldStatus == 1 || oldStatus == 2)) {
            needRefund = true;
        }
        if (needRefund) {
            List<SalesOrderItem> items = salesOrderItemMapper.selectByOrderId(id);
            for (SalesOrderItem item : items) {
                stockService.updateQuantity(item.getProductId(), item.getQuantity());
            }
            // 退还余额
            SysUser user = sysUserMapper.selectByIdForUpdate(order.getUserId());
            if (user != null) {
                BigDecimal refundAmount = order.getTotalAmount();
                sysUserMapper.updateBalance(order.getUserId(), refundAmount);
                BigDecimal newBalance = user.getBalance().add(refundAmount);
                BalanceLog log = new BalanceLog();
                log.setUserId(order.getUserId());
                log.setType(3);
                log.setAmount(refundAmount);
                log.setBalance(newBalance);
                log.setOrderNo(order.getOrderNo());
                log.setRemark(status == 5 ? "订单退款" : "订单取消退款");
                balanceLogMapper.insert(log);
            }
        }
        SalesOrder updateOrder = new SalesOrder();
        updateOrder.setId(id);
        updateOrder.setStatus(status);
        salesOrderMapper.update(updateOrder);
    }

    /**
     * 用户支付订单（余额支付）
     * 校验支付密码 → 检查余额 → 扣减余额 → 扣减库存 → 记录流水 → 更新状态
     */
    @Override
    @Transactional
    public void payOrder(Integer orderId, String payPassword) {
        SalesOrder order = salesOrderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new RuntimeException("该订单不是待支付状态");
        }
        // 悲观锁查询用户
        SysUser user = sysUserMapper.selectByIdForUpdate(order.getUserId());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (user.getPayPassword() == null) {
            throw new RuntimeException("请先设置支付密码");
        }
        // 校验支付密码
        String md5PayPwd = DigestUtils.md5DigestAsHex(payPassword.getBytes(StandardCharsets.UTF_8));
        if (!md5PayPwd.equals(user.getPayPassword())) {
            throw new RuntimeException("支付密码错误");
        }
        // 校验余额
        BigDecimal totalAmount = order.getTotalAmount();
        if (user.getBalance().compareTo(totalAmount) < 0) {
            throw new RuntimeException("余额不足，当前余额：" + user.getBalance() + "元，需支付：" + totalAmount + "元");
        }
        // 扣减余额（原子操作）
        int rows = sysUserMapper.updateBalance(order.getUserId(), totalAmount.negate());
        if (rows == 0) {
            throw new RuntimeException("余额不足，扣款失败");
        }
        // 扣减库存
        List<SalesOrderItem> items = salesOrderItemMapper.selectByOrderId(orderId);
        for (SalesOrderItem item : items) {
            stockService.updateQuantity(item.getProductId(), -item.getQuantity());
        }
        // 记录余额流水
        BigDecimal newBalance = user.getBalance().subtract(totalAmount);
        BalanceLog log = new BalanceLog();
        log.setUserId(order.getUserId());
        log.setType(2);
        log.setAmount(totalAmount);
        log.setBalance(newBalance);
        log.setOrderNo(order.getOrderNo());
        log.setRemark("订单支付");
        balanceLogMapper.insert(log);
        // 更新订单状态为已支付
        SalesOrder updateOrder = new SalesOrder();
        updateOrder.setId(orderId);
        updateOrder.setStatus(1);
        salesOrderMapper.update(updateOrder);
    }
}
