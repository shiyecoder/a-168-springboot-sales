package com.fruitsales.service.impl;

import com.fruitsales.common.PageResult;
import com.fruitsales.entity.*;
import com.fruitsales.mapper.*;
import com.fruitsales.service.RefundOrderService;
import com.fruitsales.service.StockService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
public class RefundOrderServiceImpl implements RefundOrderService {

    @Autowired
    private RefundOrderMapper refundOrderMapper;

    @Autowired
    private SalesOrderMapper salesOrderMapper;

    @Autowired
    private SalesOrderItemMapper salesOrderItemMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private BalanceLogMapper balanceLogMapper;

    @Autowired
    private StockService stockService;

    @Override
    public PageResult<RefundOrder> list(int pageNum, int pageSize, String keyword, Integer userId, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<RefundOrder> list = refundOrderMapper.selectAll(keyword, userId, status);
        PageInfo<RefundOrder> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    @Override
    public RefundOrder getById(Integer id) {
        return refundOrderMapper.selectById(id);
    }

    @Override
    @Transactional
    public void apply(RefundOrder refundOrder) {
        SalesOrder order = salesOrderMapper.selectById(refundOrder.getOrderId());
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 1 && order.getStatus() != 2) {
            throw new RuntimeException("当前订单状态不允许申请退款");
        }
        RefundOrder existing = refundOrderMapper.selectByOrderId(refundOrder.getOrderId());
        if (existing != null) {
            throw new RuntimeException("该订单已有进行中的退款申请");
        }
        String refundNo = "RF" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date())
                + (int) (Math.random() * 1000);
        refundOrder.setRefundNo(refundNo);
        refundOrder.setStatus(0);
        if (refundOrder.getAmount() == null) {
            refundOrder.setAmount(order.getTotalAmount());
        }
        refundOrderMapper.insert(refundOrder);

        SalesOrder updateOrder = new SalesOrder();
        updateOrder.setId(order.getId());
        updateOrder.setStatus(6);
        salesOrderMapper.update(updateOrder);
    }

    @Override
    @Transactional
    public void approve(Integer id, Integer handlerId) {
        RefundOrder refund = refundOrderMapper.selectById(id);
        if (refund == null) {
            throw new RuntimeException("退款单不存在");
        }
        if (refund.getStatus() != 0 && refund.getStatus() != 4) {
            throw new RuntimeException("当前退款状态不允许审批");
        }

        RefundOrder update = new RefundOrder();
        update.setId(id);
        update.setStatus(1);
        update.setHandlerId(handlerId);
        refundOrderMapper.update(update);

        SalesOrder order = salesOrderMapper.selectById(refund.getOrderId());

        List<SalesOrderItem> items = salesOrderItemMapper.selectByOrderId(refund.getOrderId());
        for (SalesOrderItem item : items) {
            stockService.updateQuantity(item.getProductId(), item.getQuantity());
        }

        BigDecimal refundAmount = refund.getAmount();
        SysUser user = sysUserMapper.selectByIdForUpdate(refund.getUserId());
        if (user != null) {
            sysUserMapper.updateBalance(refund.getUserId(), refundAmount);
            BigDecimal newBalance = user.getBalance().add(refundAmount);
            BalanceLog log = new BalanceLog();
            log.setUserId(refund.getUserId());
            log.setType(3);
            log.setAmount(refundAmount);
            log.setBalance(newBalance);
            log.setOrderNo(order != null ? order.getOrderNo() : refund.getRefundNo());
            log.setRemark("退款审批通过");
            balanceLogMapper.insert(log);
        }

        RefundOrder completeUpdate = new RefundOrder();
        completeUpdate.setId(id);
        completeUpdate.setStatus(3);
        refundOrderMapper.update(completeUpdate);

        SalesOrder orderUpdate = new SalesOrder();
        orderUpdate.setId(refund.getOrderId());
        orderUpdate.setStatus(5);
        salesOrderMapper.update(orderUpdate);
    }

    @Override
    @Transactional
    public void reject(Integer id, String rejectReason, Integer handlerId) {
        RefundOrder refund = refundOrderMapper.selectById(id);
        if (refund == null) {
            throw new RuntimeException("退款单不存在");
        }
        if (refund.getStatus() != 0 && refund.getStatus() != 4) {
            throw new RuntimeException("当前退款状态不允许拒绝");
        }

        RefundOrder update = new RefundOrder();
        update.setId(id);
        update.setStatus(2);
        update.setRejectReason(rejectReason);
        update.setHandlerId(handlerId);
        refundOrderMapper.update(update);

        SalesOrder orderUpdate = new SalesOrder();
        orderUpdate.setId(refund.getOrderId());
        orderUpdate.setStatus(1);
        salesOrderMapper.update(orderUpdate);
    }

    @Override
    @Transactional
    public void escalate(Integer id) {
        RefundOrder refund = refundOrderMapper.selectById(id);
        if (refund == null) {
            throw new RuntimeException("退款单不存在");
        }
        if (refund.getStatus() != 2) {
            throw new RuntimeException("只有被拒绝的退款才能申请管理员介入");
        }

        RefundOrder update = new RefundOrder();
        update.setId(id);
        update.setStatus(4);
        refundOrderMapper.update(update);
    }
}
