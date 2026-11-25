package com.fruitsales.task;

import com.fruitsales.mapper.SalesOrderMapper;
import com.fruitsales.entity.SalesOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class OrderAutoCloseTask {

    @Autowired
    private SalesOrderMapper salesOrderMapper;

    /**
     * 每5分钟执行一次，自动取消超过30分钟未支付的订单
     */
    @Scheduled(fixedRate = 300000)
    public void autoCloseUnpaidOrders() {
        List<SalesOrder> expiredOrders = salesOrderMapper.selectExpiredUnpaid(30);
        for (SalesOrder order : expiredOrders) {
            SalesOrder update = new SalesOrder();
            update.setId(order.getId());
            update.setStatus(4);
            salesOrderMapper.update(update);
        }
    }
}
