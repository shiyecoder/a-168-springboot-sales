package com.fruitsales.controller;

import com.fruitsales.common.PageResult;
import com.fruitsales.common.Result;
import com.fruitsales.entity.Stock;
import com.fruitsales.service.StockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 库存控制器
 * 提供库存查询、更新及预警查询接口
 */
@RestController
@RequestMapping("/api/stock")
public class StockController {

    @Autowired
    private StockService stockService;

    /**
     * 分页查询库存列表
     *
     * @param pageNum  当前页码，默认1
     * @param pageSize 每页大小，默认10
     * @param keyword  搜索关键词
     * @return 分页库存列表
     */
    @GetMapping("/list")
    public Result<PageResult<Stock>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer categoryId) {
        PageResult<Stock> pageResult = stockService.list(pageNum, pageSize, keyword, categoryId);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询库存详情
     *
     * @param id 库存ID
     * @return 库存信息
     */
    @GetMapping("/{id}")
    public Result<Stock> getById(@PathVariable Integer id) {
        Stock stock = stockService.getById(id);
        return Result.success(stock);
    }

    /**
     * 新增库存记录
     *
     * @param stock 库存信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> save(@RequestBody Stock stock) {
        stockService.save(stock);
        return Result.success();
    }

    /**
     * 更新库存信息
     *
     * @param stock 库存信息
     * @return 操作结果
     */
    @PutMapping
    public Result<?> update(@RequestBody Stock stock) {
        stockService.update(stock);
        return Result.success();
    }

    /**
     * 获取库存预警列表
     * 返回库存数量低于预警阈值的商品列表
     *
     * @return 预警库存列表
     */
    @GetMapping("/warning")
    public Result<List<Stock>> getWarningList() {
        List<Stock> warningList = stockService.getWarningList();
        return Result.success(warningList);
    }
}
