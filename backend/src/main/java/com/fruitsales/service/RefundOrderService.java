package com.fruitsales.service;

import com.fruitsales.common.PageResult;
import com.fruitsales.entity.RefundOrder;

public interface RefundOrderService {

    PageResult<RefundOrder> list(int pageNum, int pageSize, String keyword, Integer userId, Integer status);

    RefundOrder getById(Integer id);

    void apply(RefundOrder refundOrder);

    void approve(Integer id, Integer handlerId);

    void reject(Integer id, String rejectReason, Integer handlerId);

    void escalate(Integer id);
}
