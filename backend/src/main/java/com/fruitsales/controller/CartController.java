package com.fruitsales.controller;

import com.fruitsales.common.Result;
import com.fruitsales.entity.Cart;
import com.fruitsales.entity.SysUser;
import com.fruitsales.service.CartService;
import com.fruitsales.service.impl.SysUserServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 购物车控制器
 * 提供购物车的增删改查接口
 */
@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    /**
     * 查询当前用户的购物车列表
     *
     * @param token 用户令牌
     * @return 购物车列表
     */
    @GetMapping("/list")
    public Result<List<Cart>> list(@RequestHeader(value = "token", required = false) String token) {
        SysUser user = SysUserServiceImpl.USER_MAP.get(token);
        if (user == null) {
            return Result.error(401, "未登录");
        }
        List<Cart> list = cartService.listByUserId(user.getId());
        return Result.success(list);
    }

    /**
     * 添加商品到购物车
     *
     * @param token  用户令牌
     * @param params 包含productId和quantity的参数
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result<?> add(@RequestHeader(value = "token", required = false) String token,
                         @RequestBody Map<String, Integer> params) {
        SysUser user = SysUserServiceImpl.USER_MAP.get(token);
        if (user == null) {
            return Result.error(401, "未登录");
        }
        try {
            Integer productId = params.get("productId");
            Integer quantity = params.get("quantity");
            if (quantity == null || quantity <= 0) {
                quantity = 1;
            }
            cartService.add(user.getId(), productId, quantity);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新购物车商品数量
     *
     * @param params 包含id和quantity的参数
     * @return 操作结果
     */
    @PutMapping("/quantity")
    public Result<?> updateQuantity(@RequestBody Map<String, Integer> params) {
        try {
            cartService.updateQuantity(params.get("id"), params.get("quantity"));
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新购物车记录的选中状态
     *
     * @param params 包含id和checked的参数
     * @return 操作结果
     */
    @PutMapping("/check")
    public Result<?> updateChecked(@RequestBody Map<String, Integer> params) {
        cartService.updateChecked(params.get("id"), params.get("checked"));
        return Result.success();
    }

    /**
     * 全选/取消全选购物车
     *
     * @param token  用户令牌
     * @param params 包含checked的参数
     * @return 操作结果
     */
    @PutMapping("/checkAll")
    public Result<?> updateCheckedAll(@RequestHeader(value = "token", required = false) String token,
                                      @RequestBody Map<String, Integer> params) {
        SysUser user = SysUserServiceImpl.USER_MAP.get(token);
        if (user == null) {
            return Result.error(401, "未登录");
        }
        cartService.updateCheckedAll(user.getId(), params.get("checked"));
        return Result.success();
    }

    /**
     * 删除单条购物车记录
     *
     * @param id 购物车ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        cartService.delete(id);
        return Result.success();
    }

    /**
     * 删除当前用户所有已选中的购物车记录
     *
     * @param token 用户令牌
     * @return 操作结果
     */
    @DeleteMapping("/checked")
    public Result<?> deleteChecked(@RequestHeader(value = "token", required = false) String token) {
        SysUser user = SysUserServiceImpl.USER_MAP.get(token);
        if (user == null) {
            return Result.error(401, "未登录");
        }
        cartService.deleteChecked(user.getId());
        return Result.success();
    }

    /**
     * 获取当前用户购物车商品数量（用于角标显示）
     *
     * @param token 用户令牌
     * @return 购物车商品种类数
     */
    @GetMapping("/count")
    public Result<Integer> count(@RequestHeader(value = "token", required = false) String token) {
        SysUser user = SysUserServiceImpl.USER_MAP.get(token);
        if (user == null) {
            return Result.error(401, "未登录");
        }
        int count = cartService.countByUserId(user.getId());
        return Result.success(count);
    }
}
