package com.fruitsales.mapper;

import com.fruitsales.entity.ProductQuestion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProductQuestionMapper {

    List<ProductQuestion> selectByProductId(@Param("productId") Integer productId);

    ProductQuestion selectById(@Param("id") Integer id);

    int insert(ProductQuestion question);

    int updateReply(ProductQuestion question);
}
