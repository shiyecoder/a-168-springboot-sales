package com.fruitsales.mapper;

import com.fruitsales.entity.Stock;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 库存Mapper接口
 * 定义库存相关的数据库操作方法
 */
@Mapper
public interface StockMapper {

    /**
     * 查询所有库存记录（支持条件过滤）
     *
     * @param keyword 搜索关键词（商品名称模糊匹配）
     * @return 库存列表
     */
    List<Stock> selectAll(@Param("keyword") String keyword, @Param("categoryId") Integer categoryId);

    /**
     * 根据ID查询库存
     *
     * @param id 库存ID
     * @return 库存信息
     */
    Stock selectById(@Param("id") Integer id);

    /**
     * 根据商品ID查询库存
     *
     * @param productId 商品ID
     * @return 库存信息
     */
    Stock selectByProductId(@Param("productId") Integer productId);

    /**
     * 新增库存记录
     *
     * @param stock 库存信息
     * @return 影响行数
     */
    int insert(Stock stock);

    /**
     * 更新库存信息
     *
     * @param stock 库存信息
     * @return 影响行数
     */
    int update(Stock stock);

    /**
     * 删除库存记录
     *
     * @param id 库存ID
     * @return 影响行数
     */
    int delete(@Param("id") Integer id);

    /**
     * 查询库存预警列表（库存数量 <= 预警阈值）
     *
     * @return 库存预警列表
     */
    List<Stock> selectWarning();
}
