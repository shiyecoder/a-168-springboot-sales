package com.fruitsales.controller;

import com.fruitsales.common.PageResult;
import com.fruitsales.common.Result;
import com.fruitsales.entity.RefundOrder;
import com.fruitsales.entity.SysUser;
import com.fruitsales.service.RefundOrderService;
import com.fruitsales.service.impl.SysUserServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/refund")
public class RefundOrderController {

    @Autowired
    private RefundOrderService refundOrderService;

    @GetMapping("/list")
    public Result<PageResult<RefundOrder>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) Integer status,
            @RequestHeader(value = "token", required = false) String token) {
        SysUser currentUser = SysUserServiceImpl.USER_MAP.get(token);
        if (currentUser != null && currentUser.getRoleId() != null && currentUser.getRoleId() == 4) {
            userId = currentUser.getId();
        }
        PageResult<RefundOrder> pageResult = refundOrderService.list(pageNum, pageSize, keyword, userId, status);
        return Result.success(pageResult);
    }

    @GetMapping("/{id}")
    public Result<RefundOrder> getById(@PathVariable Integer id) {
        RefundOrder refundOrder = refundOrderService.getById(id);
        return Result.success(refundOrder);
    }

    @PostMapping
    public Result<?> apply(@RequestBody RefundOrder refundOrder,
                           @RequestHeader(value = "token", required = false) String token) {
        try {
            SysUser currentUser = SysUserServiceImpl.USER_MAP.get(token);
            if (currentUser == null) {
                return Result.error(401, "未登录");
            }
            refundOrder.setUserId(currentUser.getId());
            refundOrderService.apply(refundOrder);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/approve")
    public Result<?> approve(@RequestBody Map<String, Integer> params,
                             @RequestHeader(value = "token", required = false) String token) {
        try {
            SysUser currentUser = SysUserServiceImpl.USER_MAP.get(token);
            if (currentUser == null) {
                return Result.error(401, "未登录");
            }
            Integer id = params.get("id");
            refundOrderService.approve(id, currentUser.getId());
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/reject")
    public Result<?> reject(@RequestBody Map<String, String> params,
                            @RequestHeader(value = "token", required = false) String token) {
        try {
            SysUser currentUser = SysUserServiceImpl.USER_MAP.get(token);
            if (currentUser == null) {
                return Result.error(401, "未登录");
            }
            Integer id = Integer.parseInt(params.get("id"));
            String rejectReason = params.get("rejectReason");
            refundOrderService.reject(id, rejectReason, currentUser.getId());
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/escalate/{id}")
    public Result<?> escalate(@PathVariable Integer id) {
        try {
            refundOrderService.escalate(id);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
