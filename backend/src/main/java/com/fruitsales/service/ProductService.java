package com.fruitsales.service;

import com.fruitsales.common.PageResult;
import com.fruitsales.entity.Product;

/**
 * 商品服务接口
 * 定义商品相关的业务逻辑方法
 */
public interface ProductService {

    /**
     * 分页查询商品列表（支持多条件过滤）
     *
     * @param pageNum    当前页码
     * @param pageSize   每页大小
     * @param keyword    搜索关键词
     * @param categoryId 分类ID
     * @param supplierId 供应商ID
     * @param status     商品状态
     * @return 分页结果
     */
    PageResult<Product> list(int pageNum, int pageSize, String keyword, Integer categoryId, Integer supplierId, Integer status);

    /**
     * 根据ID查询商品
     *
     * @param id 商品ID
     * @return 商品信息
     */
    Product getById(Integer id);

    /**
     * 新增商品
     *
     * @param product 商品信息
     */
    void save(Product product);

    /**
     * 更新商品
     *
     * @param product 商品信息
     */
    void update(Product product);

    /**
     * 删除商品
     *
     * @param id 商品ID
     */
    void delete(Integer id);
}
