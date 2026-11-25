package com.fruitsales.service.impl;

import com.fruitsales.common.PageResult;
import com.fruitsales.entity.Product;
import com.fruitsales.entity.Stock;
import com.fruitsales.mapper.ProductMapper;
import com.fruitsales.mapper.StockMapper;
import com.fruitsales.service.StockService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 库存服务实现类
 * 实现库存的增删改查及库存预警等业务逻辑
 */
@Service
public class StockServiceImpl implements StockService {

    @Autowired
    private StockMapper stockMapper;

    @Autowired
    private ProductMapper productMapper;

    /**
     * 分页查询库存列表
     */
    @Override
    public PageResult<Stock> list(int pageNum, int pageSize, String keyword, Integer categoryId) {
        PageHelper.startPage(pageNum, pageSize);
        List<Stock> list = stockMapper.selectAll(keyword, categoryId);
        PageInfo<Stock> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /**
     * 根据ID查询库存详情
     */
    @Override
    public Stock getById(Integer id) {
        return stockMapper.selectById(id);
    }

    /**
     * 新增库存记录
     */
    @Override
    public void save(Stock stock) {
        stockMapper.insert(stock);
    }

    /**
     * 更新库存信息
     */
    @Override
    public void update(Stock stock) {
        stockMapper.update(stock);
    }

    /**
     * 更新库存数量
     * 根据商品ID查找库存记录，增加或减少库存数量
     */
    @Override
    @Transactional
    public void updateQuantity(Integer productId, Integer quantity) {
        Stock stock = stockMapper.selectByProductId(productId);
        if (stock == null) {
            // 如果该商品没有库存记录，则新建一条
            stock = new Stock();
            stock.setProductId(productId);
            stock.setQuantity(quantity);
            stock.setWarningThreshold(10);
            stockMapper.insert(stock);
        } else {
            // 更新库存数量
            stock.setQuantity(stock.getQuantity() + quantity);
            if (stock.getQuantity() < 0) {
                throw new RuntimeException("库存不足");
            }
            stockMapper.update(stock);
            // 库存为0时自动下架商品
            if (stock.getQuantity() <= 0) {
                Product product = new Product();
                product.setId(productId);
                product.setStatus(0);
                productMapper.update(product);
            }
        }
    }

    /**
     * 获取库存预警列表
     */
    @Override
    public List<Stock> getWarningList() {
        return stockMapper.selectWarning();
    }
}
