package com.fruitsales.controller;

import com.fruitsales.common.PageResult;
import com.fruitsales.common.Result;
import com.fruitsales.entity.ProductQuestion;
import com.fruitsales.service.ProductQuestionService;
import com.fruitsales.service.impl.SysUserServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/question")
public class ProductQuestionController {

    @Autowired
    private ProductQuestionService productQuestionService;

    private Integer getUserId(String token) {
        if (token == null || !SysUserServiceImpl.TOKEN_MAP.containsKey(token)) {
            return null;
        }
        return SysUserServiceImpl.TOKEN_MAP.get(token);
    }

    @GetMapping("/list")
    public Result<PageResult<ProductQuestion>> list(
            @RequestParam Integer productId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<ProductQuestion> pageResult = productQuestionService.listByProductId(productId, pageNum, pageSize);
        return Result.success(pageResult);
    }

    @PostMapping
    public Result<?> ask(@RequestBody ProductQuestion question,
                         @RequestHeader(value = "token", required = false) String token) {
        Integer userId = getUserId(token);
        if (userId == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        question.setUserId(userId);
        try {
            productQuestionService.ask(question);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/reply")
    public Result<?> reply(@RequestBody Map<String, Object> params,
                           @RequestHeader(value = "token", required = false) String token) {
        Integer userId = getUserId(token);
        if (userId == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        try {
            Integer id = (Integer) params.get("id");
            String replyContent = (String) params.get("replyContent");
            productQuestionService.reply(id, replyContent, userId);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
