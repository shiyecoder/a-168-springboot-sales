package com.fruitsales.controller;

import com.fruitsales.common.PageResult;
import com.fruitsales.common.Result;
import com.fruitsales.entity.Product;
import com.fruitsales.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 商品控制器
 * 提供商品的增删改查接口
 */
@RestController
@RequestMapping("/api/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    /**
     * 分页查询商品列表（支持多条件过滤）
     *
     * @param pageNum    当前页码，默认1
     * @param pageSize   每页大小，默认10
     * @param keyword    搜索关键词
     * @param categoryId 分类ID
     * @param supplierId 供应商ID
     * @param status     商品状态
     * @return 分页商品列表
     */
    @GetMapping("/list")
    public Result<PageResult<Product>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) Integer supplierId,
            @RequestParam(required = false) Integer status) {
        PageResult<Product> pageResult = productService.list(pageNum, pageSize, keyword, categoryId, supplierId, status);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询商品详情
     *
     * @param id 商品ID
     * @return 商品信息
     */
    @GetMapping("/{id}")
    public Result<Product> getById(@PathVariable Integer id) {
        Product product = productService.getById(id);
        return Result.success(product);
    }

    /**
     * 新增商品
     *
     * @param product 商品信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> save(@RequestBody Product product) {
        productService.save(product);
        return Result.success();
    }

    /**
     * 更新商品信息
     *
     * @param product 商品信息
     * @return 操作结果
     */
    @PutMapping
    public Result<?> update(@RequestBody Product product) {
        productService.update(product);
        return Result.success();
    }

    /**
     * 删除商品
     *
     * @param id 商品ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        productService.delete(id);
        return Result.success();
    }
}
