package com.fruitsales.mapper;

import com.fruitsales.entity.RefundOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RefundOrderMapper {

    List<RefundOrder> selectAll(@Param("keyword") String keyword,
                                @Param("userId") Integer userId,
                                @Param("status") Integer status);

    RefundOrder selectById(@Param("id") Integer id);

    RefundOrder selectByOrderId(@Param("orderId") Integer orderId);

    int insert(RefundOrder refundOrder);

    int update(RefundOrder refundOrder);
}
