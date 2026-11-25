package com.fruitsales.mapper;

import com.fruitsales.entity.ProductReview;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface ProductReviewMapper {

    List<ProductReview> selectByProductId(@Param("productId") Integer productId);

    ProductReview selectByOrderIdAndProductId(@Param("orderId") Integer orderId,
                                              @Param("productId") Integer productId);

    List<Map<String, Object>> selectStatsByProductId(@Param("productId") Integer productId);

    int insert(ProductReview review);

    int countByProductId(@Param("productId") Integer productId);

    Double avgRatingByProductId(@Param("productId") Integer productId);
}
