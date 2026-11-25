package com.fruitsales.service.impl;

import com.fruitsales.common.PageResult;
import com.fruitsales.entity.ProductReview;
import com.fruitsales.entity.SalesOrder;
import com.fruitsales.entity.SalesOrderItem;
import com.fruitsales.mapper.ProductReviewMapper;
import com.fruitsales.mapper.SalesOrderItemMapper;
import com.fruitsales.mapper.SalesOrderMapper;
import com.fruitsales.service.ProductReviewService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class ProductReviewServiceImpl implements ProductReviewService {

    @Autowired
    private ProductReviewMapper productReviewMapper;

    @Autowired
    private SalesOrderMapper salesOrderMapper;

    @Autowired
    private SalesOrderItemMapper salesOrderItemMapper;

    @Override
    public PageResult<ProductReview> listByProductId(Integer productId, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<ProductReview> list = productReviewMapper.selectByProductId(productId);
        PageInfo<ProductReview> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    @Override
    public Map<String, Object> getStats(Integer productId) {
        List<Map<String, Object>> statsList = productReviewMapper.selectStatsByProductId(productId);
        if (statsList != null && !statsList.isEmpty()) {
            return statsList.get(0);
        }
        return null;
    }

    @Override
    @Transactional
    public void save(ProductReview review) {
        SalesOrder order = salesOrderMapper.selectById(review.getOrderId());
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 3) {
            throw new RuntimeException("只有已完成的订单才能评价");
        }

        ProductReview existing = productReviewMapper.selectByOrderIdAndProductId(
                review.getOrderId(), review.getProductId());
        if (existing != null) {
            throw new RuntimeException("该商品已评价，请勿重复评价");
        }

        productReviewMapper.insert(review);

        // 检查该订单所有商品是否都已评价，若是则标记订单为已评价
        List<SalesOrderItem> items = salesOrderItemMapper.selectByOrderId(review.getOrderId());
        boolean allReviewed = true;
        for (SalesOrderItem item : items) {
            ProductReview r = productReviewMapper.selectByOrderIdAndProductId(
                    review.getOrderId(), item.getProductId());
            if (r == null) {
                allReviewed = false;
                break;
            }
        }
        if (allReviewed) {
            SalesOrder updateOrder = new SalesOrder();
            updateOrder.setId(review.getOrderId());
            updateOrder.setIsReviewed(1);
            salesOrderMapper.update(updateOrder);
        }
    }
}
