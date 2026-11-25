package com.fruitsales.service;

import com.fruitsales.common.PageResult;
import com.fruitsales.entity.Stock;

import java.util.List;

/**
 * 库存服务接口
 * 定义库存相关的业务逻辑方法
 */
public interface StockService {

    /**
     * 分页查询库存列表
     *
     * @param pageNum  当前页码
     * @param pageSize 每页大小
     * @param keyword  搜索关键词
     * @return 分页结果
     */
    PageResult<Stock> list(int pageNum, int pageSize, String keyword, Integer categoryId);

    /**
     * 根据ID查询库存
     *
     * @param id 库存ID
     * @return 库存信息
     */
    Stock getById(Integer id);

    /**
     * 新增库存记录
     *
     * @param stock 库存信息
     */
    void save(Stock stock);

    /**
     * 更新库存信息
     *
     * @param stock 库存信息
     */
    void update(Stock stock);

    /**
     * 更新库存数量（增加或减少）
     *
     * @param productId 商品ID
     * @param quantity  变化数量（正数为增加，负数为减少）
     */
    void updateQuantity(Integer productId, Integer quantity);

    /**
     * 获取库存预警列表
     *
     * @return 预警库存列表
     */
    List<Stock> getWarningList();
}
