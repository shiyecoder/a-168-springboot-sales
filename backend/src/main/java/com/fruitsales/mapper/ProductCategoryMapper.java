package com.fruitsales.mapper;

import com.fruitsales.entity.ProductCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品分类Mapper接口
 * 定义商品分类相关的数据库操作方法
 */
@Mapper
public interface ProductCategoryMapper {

    /**
     * 查询所有分类（支持条件过滤）
     *
     * @param keyword 搜索关键词（分类名称模糊匹配）
     * @param status  分类状态
     * @return 分类列表
     */
    List<ProductCategory> selectAll(@Param("keyword") String keyword, @Param("status") Integer status);

    /**
     * 根据ID查询分类
     *
     * @param id 分类ID
     * @return 分类信息
     */
    ProductCategory selectById(@Param("id") Integer id);

    /**
     * 新增分类
     *
     * @param category 分类信息
     * @return 影响行数
     */
    int insert(ProductCategory category);

    /**
     * 更新分类信息
     *
     * @param category 分类信息
     * @return 影响行数
     */
    int update(ProductCategory category);

    /**
     * 删除分类
     *
     * @param id 分类ID
     * @return 影响行数
     */
    int delete(@Param("id") Integer id);
}
