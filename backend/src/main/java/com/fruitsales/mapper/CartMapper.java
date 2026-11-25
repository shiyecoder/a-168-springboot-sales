package com.fruitsales.mapper;

import com.fruitsales.entity.Cart;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 购物车Mapper接口
 * 定义购物车相关的数据库操作方法
 */
@Mapper
public interface CartMapper {

    /**
     * 根据用户ID查询购物车列表（关联商品和库存信息）
     *
     * @param userId 用户ID
     * @return 购物车列表
     */
    List<Cart> selectByUserId(@Param("userId") Integer userId);

    /**
     * 根据用户ID和商品ID查询购物车记录
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @return 购物车记录
     */
    Cart selectByUserAndProduct(@Param("userId") Integer userId, @Param("productId") Integer productId);

    /**
     * 新增购物车记录
     *
     * @param cart 购物车信息
     * @return 影响行数
     */
    int insert(Cart cart);

    /**
     * 更新购物车记录（动态SET）
     *
     * @param cart 购物车信息
     * @return 影响行数
     */
    int update(Cart cart);

    /**
     * 增量更新商品数量
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @param quantity  增加的数量
     * @return 影响行数
     */
    int updateQuantityIncrement(@Param("userId") Integer userId,
                                @Param("productId") Integer productId,
                                @Param("quantity") Integer quantity);

    /**
     * 根据ID删除购物车记录
     *
     * @param id 购物车ID
     * @return 影响行数
     */
    int delete(@Param("id") Integer id);

    /**
     * 根据用户ID和商品ID列表批量删除
     *
     * @param userId     用户ID
     * @param productIds 商品ID列表
     * @return 影响行数
     */
    int deleteByUserAndProducts(@Param("userId") Integer userId,
                                @Param("productIds") List<Integer> productIds);

    /**
     * 更新单条记录的选中状态
     *
     * @param id      购物车ID
     * @param checked 选中状态
     * @return 影响行数
     */
    int updateChecked(@Param("id") Integer id, @Param("checked") Integer checked);

    /**
     * 更新用户所有购物车记录的选中状态
     *
     * @param userId  用户ID
     * @param checked 选中状态
     * @return 影响行数
     */
    int updateCheckedAll(@Param("userId") Integer userId, @Param("checked") Integer checked);

    /**
     * 统计用户购物车中的商品种类数
     *
     * @param userId 用户ID
     * @return 商品种类数
     */
    int countByUserId(@Param("userId") Integer userId);

    /**
     * 查询用户已选中的购物车记录（关联商品和库存信息）
     *
     * @param userId 用户ID
     * @return 已选中的购物车列表
     */
    List<Cart> selectCheckedByUserId(@Param("userId") Integer userId);
}
