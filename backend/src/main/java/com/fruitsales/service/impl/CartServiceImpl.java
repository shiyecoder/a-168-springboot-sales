package com.fruitsales.service.impl;

import com.fruitsales.entity.Cart;
import com.fruitsales.entity.Product;
import com.fruitsales.mapper.CartMapper;
import com.fruitsales.mapper.ProductMapper;
import com.fruitsales.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 购物车服务实现类
 * 实现购物车的增删改查等业务逻辑
 */
@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private ProductMapper productMapper;

    @Override
    public List<Cart> listByUserId(Integer userId) {
        return cartMapper.selectByUserId(userId);
    }

    @Override
    @Transactional
    public void add(Integer userId, Integer productId, Integer quantity) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }
        if (product.getStatus() == null || product.getStatus() != 1) {
            throw new RuntimeException("该商品已下架");
        }
        if (product.getStockQuantity() == null || product.getStockQuantity() <= 0) {
            throw new RuntimeException("该商品库存不足");
        }

        Cart existing = cartMapper.selectByUserAndProduct(userId, productId);
        if (existing != null) {
            int newQuantity = existing.getQuantity() + quantity;
            if (product.getStockQuantity() < newQuantity) {
                throw new RuntimeException("库存不足，当前库存：" + product.getStockQuantity());
            }
            cartMapper.updateQuantityIncrement(userId, productId, quantity);
        } else {
            if (product.getStockQuantity() < quantity) {
                throw new RuntimeException("库存不足，当前库存：" + product.getStockQuantity());
            }
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setProductId(productId);
            cart.setQuantity(quantity);
            cart.setChecked(1);
            cartMapper.insert(cart);
        }
    }

    @Override
    public void updateQuantity(Integer id, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new RuntimeException("商品数量必须大于0");
        }
        Cart cart = new Cart();
        cart.setId(id);
        cart.setQuantity(quantity);
        cartMapper.update(cart);
    }

    @Override
    public void updateChecked(Integer id, Integer checked) {
        cartMapper.updateChecked(id, checked);
    }

    @Override
    public void updateCheckedAll(Integer userId, Integer checked) {
        cartMapper.updateCheckedAll(userId, checked);
    }

    @Override
    public void delete(Integer id) {
        cartMapper.delete(id);
    }

    @Override
    @Transactional
    public void deleteChecked(Integer userId) {
        List<Cart> checkedItems = cartMapper.selectCheckedByUserId(userId);
        if (checkedItems == null || checkedItems.isEmpty()) {
            return;
        }
        List<Integer> productIds = checkedItems.stream()
                .map(Cart::getProductId)
                .collect(Collectors.toList());
        cartMapper.deleteByUserAndProducts(userId, productIds);
    }

    @Override
    public int countByUserId(Integer userId) {
        return cartMapper.countByUserId(userId);
    }

    @Override
    public List<Cart> getCheckedItems(Integer userId) {
        return cartMapper.selectCheckedByUserId(userId);
    }
}
