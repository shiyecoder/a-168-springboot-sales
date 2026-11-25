package com.fruitsales.controller;

import com.fruitsales.common.PageResult;
import com.fruitsales.common.Result;
import com.fruitsales.entity.ProductCategory;
import com.fruitsales.service.ProductCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品分类控制器
 * 提供商品分类的增删改查接口
 */
@RestController
@RequestMapping("/api/category")
public class ProductCategoryController {

    @Autowired
    private ProductCategoryService productCategoryService;

    /**
     * 分页查询分类列表
     *
     * @param pageNum  当前页码，默认1
     * @param pageSize 每页大小，默认10
     * @param keyword  搜索关键词
     * @param status   分类状态
     * @return 分页分类列表
     */
    @GetMapping("/list")
    public Result<PageResult<ProductCategory>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        PageResult<ProductCategory> pageResult = productCategoryService.list(pageNum, pageSize, keyword, status);
        return Result.success(pageResult);
    }

    /**
     * 查询所有分类（不分页，用于下拉选择框）
     *
     * @return 全部分类列表
     */
    @GetMapping("/all")
    public Result<List<ProductCategory>> listAll() {
        List<ProductCategory> list = productCategoryService.listAll();
        return Result.success(list);
    }

    /**
     * 根据ID查询分类详情
     *
     * @param id 分类ID
     * @return 分类信息
     */
    @GetMapping("/{id}")
    public Result<ProductCategory> getById(@PathVariable Integer id) {
        ProductCategory category = productCategoryService.getById(id);
        return Result.success(category);
    }

    /**
     * 新增分类
     *
     * @param category 分类信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> save(@RequestBody ProductCategory category) {
        productCategoryService.save(category);
        return Result.success();
    }

    /**
     * 更新分类信息
     *
     * @param category 分类信息
     * @return 操作结果
     */
    @PutMapping
    public Result<?> update(@RequestBody ProductCategory category) {
        productCategoryService.update(category);
        return Result.success();
    }

    /**
     * 删除分类
     *
     * @param id 分类ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        try {
            productCategoryService.delete(id);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
