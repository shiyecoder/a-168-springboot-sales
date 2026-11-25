package com.fruitsales.service;

import com.fruitsales.common.PageResult;
import com.fruitsales.entity.ProductReview;

import java.util.Map;

public interface ProductReviewService {

    PageResult<ProductReview> listByProductId(Integer productId, int pageNum, int pageSize);

    Map<String, Object> getStats(Integer productId);

    void save(ProductReview review);
}
