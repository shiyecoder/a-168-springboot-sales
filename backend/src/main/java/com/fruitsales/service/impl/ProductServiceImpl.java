package com.fruitsales.service.impl;

import com.fruitsales.common.PageResult;
import com.fruitsales.entity.Product;
import com.fruitsales.mapper.ProductMapper;
import com.fruitsales.service.ProductService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商品服务实现类
 * 实现商品的增删改查等业务逻辑
 */
@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductMapper productMapper;

    /**
     * 分页查询商品列表（支持多条件过滤）
     */
    @Override
    public PageResult<Product> list(int pageNum, int pageSize, String keyword, Integer categoryId, Integer supplierId, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Product> list = productMapper.selectAll(keyword, categoryId, supplierId, status);
        PageInfo<Product> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /**
     * 根据ID查询商品详情
     */
    @Override
    public Product getById(Integer id) {
        return productMapper.selectById(id);
    }

    /**
     * 新增商品
     */
    @Override
    public void save(Product product) {
        if (product.getStatus() == null) {
            product.setStatus(1);
        }
        productMapper.insert(product);
    }

    /**
     * 更新商品信息
     */
    @Override
    public void update(Product product) {
        productMapper.update(product);
    }

    /**
     * 删除商品
     */
    @Override
    public void delete(Integer id) {
        productMapper.delete(id);
    }
}
