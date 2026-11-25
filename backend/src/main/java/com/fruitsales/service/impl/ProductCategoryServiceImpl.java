package com.fruitsales.service.impl;

import com.fruitsales.common.PageResult;
import com.fruitsales.entity.ProductCategory;
import com.fruitsales.mapper.ProductCategoryMapper;
import com.fruitsales.mapper.ProductMapper;
import com.fruitsales.service.ProductCategoryService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商品分类服务实现类
 * 实现商品分类的增删改查等业务逻辑
 */
@Service
public class ProductCategoryServiceImpl implements ProductCategoryService {

    @Autowired
    private ProductCategoryMapper productCategoryMapper;

    @Autowired
    private ProductMapper productMapper;

    /**
     * 分页查询分类列表
     */
    @Override
    public PageResult<ProductCategory> list(int pageNum, int pageSize, String keyword, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<ProductCategory> list = productCategoryMapper.selectAll(keyword, status);
        PageInfo<ProductCategory> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /**
     * 查询所有分类（不分页）
     */
    @Override
    public List<ProductCategory> listAll() {
        return productCategoryMapper.selectAll(null, null);
    }

    /**
     * 根据ID查询分类详情
     */
    @Override
    public ProductCategory getById(Integer id) {
        return productCategoryMapper.selectById(id);
    }

    /**
     * 新增分类
     */
    @Override
    public void save(ProductCategory category) {
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        productCategoryMapper.insert(category);
    }

    /**
     * 更新分类信息
     */
    @Override
    public void update(ProductCategory category) {
        productCategoryMapper.update(category);
    }

    /**
     * 删除分类
     * 删除前检查该分类下是否有商品
     */
    @Override
    public void delete(Integer id) {
        List<?> products = productMapper.selectByCategoryId(id);
        if (products != null && !products.isEmpty()) {
            throw new RuntimeException("该分类下存在商品，无法删除");
        }
        productCategoryMapper.delete(id);
    }
}
