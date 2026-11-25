package com.fruitsales.mapper;

import com.fruitsales.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 商品Mapper接口
 * 定义商品相关的数据库操作方法
 */
@Mapper
public interface ProductMapper {

    /**
     * 查询所有商品（支持多条件过滤）
     *
     * @param keyword    搜索关键词（商品名称模糊匹配）
     * @param categoryId 分类ID
     * @param supplierId 供应商ID
     * @param status     商品状态
     * @return 商品列表
     */
    List<Product> selectAll(@Param("keyword") String keyword,
                            @Param("categoryId") Integer categoryId,
                            @Param("supplierId") Integer supplierId,
                            @Param("status") Integer status);

    /**
     * 根据ID查询商品
     *
     * @param id 商品ID
     * @return 商品信息
     */
    Product selectById(@Param("id") Integer id);

    /**
     * 根据分类ID查询商品列表
     *
     * @param categoryId 分类ID
     * @return 商品列表
     */
    List<Product> selectByCategoryId(@Param("categoryId") Integer categoryId);

    /**
     * 根据供应商ID查询商品列表
     *
     * @param supplierId 供应商ID
     * @return 商品列表
     */
    List<Product> selectBySupplierId(@Param("supplierId") Integer supplierId);

    /**
     * 新增商品
     *
     * @param product 商品信息
     * @return 影响行数
     */
    int insert(Product product);

    /**
     * 更新商品信息
     *
     * @param product 商品信息
     * @return 影响行数
     */
    int update(Product product);

    /**
     * 删除商品
     *
     * @param id 商品ID
     * @return 影响行数
     */
    int delete(@Param("id") Integer id);

    /**
     * 按分类统计商品数量
     *
     * @return 每个分类的商品数量
     */
    List<Map<String, Object>> countByCategory();
}
