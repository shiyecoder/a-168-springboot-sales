package com.fruitsales.mapper;

import com.fruitsales.entity.BalanceLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 余额流水Mapper接口
 */
@Mapper
public interface BalanceLogMapper {

    /**
     * 插入一条余额流水记录
     */
    int insert(BalanceLog log);

    /**
     * 根据用户ID查询余额流水（按时间倒序）
     */
    List<BalanceLog> selectByUserId(@Param("userId") Integer userId);
}
