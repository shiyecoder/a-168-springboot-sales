package com.fruitsales.service;

import com.fruitsales.common.PageResult;
import com.fruitsales.entity.ProductCategory;

import java.util.List;

/**
 * 商品分类服务接口
 * 定义商品分类相关的业务逻辑方法
 */
public interface ProductCategoryService {

    /**
     * 分页查询分类列表
     *
     * @param pageNum  当前页码
     * @param pageSize 每页大小
     * @param keyword  搜索关键词
     * @param status   分类状态
     * @return 分页结果
     */
    PageResult<ProductCategory> list(int pageNum, int pageSize, String keyword, Integer status);

    /**
     * 查询所有分类（不分页，用于下拉选择）
     *
     * @return 分类列表
     */
    List<ProductCategory> listAll();

    /**
     * 根据ID查询分类
     *
     * @param id 分类ID
     * @return 分类信息
     */
    ProductCategory getById(Integer id);

    /**
     * 新增分类
     *
     * @param category 分类信息
     */
    void save(ProductCategory category);

    /**
     * 更新分类
     *
     * @param category 分类信息
     */
    void update(ProductCategory category);

    /**
     * 删除分类
     *
     * @param id 分类ID
     */
    void delete(Integer id);
}
