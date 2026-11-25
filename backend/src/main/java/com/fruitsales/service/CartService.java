package com.fruitsales.service;

import com.fruitsales.entity.Cart;

import java.util.List;

/**
 * 购物车服务接口
 * 定义购物车相关的业务逻辑方法
 */
public interface CartService {

    /**
     * 根据用户ID查询购物车列表
     *
     * @param userId 用户ID
     * @return 购物车列表
     */
    List<Cart> listByUserId(Integer userId);

    /**
     * 添加商品到购物车
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @param quantity  数量
     */
    void add(Integer userId, Integer productId, Integer quantity);

    /**
     * 更新购物车商品数量
     *
     * @param id       购物车ID
     * @param quantity 新数量
     */
    void updateQuantity(Integer id, Integer quantity);

    /**
     * 更新单条记录的选中状态
     *
     * @param id      购物车ID
     * @param checked 选中状态
     */
    void updateChecked(Integer id, Integer checked);

    /**
     * 更新用户所有购物车记录的选中状态
     *
     * @param userId  用户ID
     * @param checked 选中状态
     */
    void updateCheckedAll(Integer userId, Integer checked);

    /**
     * 根据ID删除购物车记录
     *
     * @param id 购物车ID
     */
    void delete(Integer id);

    /**
     * 删除用户所有已选中的购物车记录
     *
     * @param userId 用户ID
     */
    void deleteChecked(Integer userId);

    /**
     * 统计用户购物车中的商品种类数
     *
     * @param userId 用户ID
     * @return 商品种类数
     */
    int countByUserId(Integer userId);

    /**
     * 获取用户已选中的购物车记录
     *
     * @param userId 用户ID
     * @return 已选中的购物车列表
     */
    List<Cart> getCheckedItems(Integer userId);
}
