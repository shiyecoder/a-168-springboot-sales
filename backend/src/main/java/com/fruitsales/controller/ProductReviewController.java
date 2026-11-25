package com.fruitsales.controller;

import com.fruitsales.common.PageResult;
import com.fruitsales.common.Result;
import com.fruitsales.entity.ProductReview;
import com.fruitsales.service.ProductReviewService;
import com.fruitsales.service.impl.SysUserServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/review")
public class ProductReviewController {

    @Autowired
    private ProductReviewService productReviewService;

    private Integer getUserId(String token) {
        if (token == null || !SysUserServiceImpl.TOKEN_MAP.containsKey(token)) {
            return null;
        }
        return SysUserServiceImpl.TOKEN_MAP.get(token);
    }

    @GetMapping("/list")
    public Result<PageResult<ProductReview>> list(
            @RequestParam Integer productId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<ProductReview> pageResult = productReviewService.listByProductId(productId, pageNum, pageSize);
        return Result.success(pageResult);
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats(@RequestParam Integer productId) {
        Map<String, Object> stats = productReviewService.getStats(productId);
        return Result.success(stats);
    }

    @PostMapping
    public Result<?> save(@RequestBody ProductReview review,
                          @RequestHeader(value = "token", required = false) String token) {
        Integer userId = getUserId(token);
        if (userId == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        review.setUserId(userId);
        try {
            productReviewService.save(review);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
