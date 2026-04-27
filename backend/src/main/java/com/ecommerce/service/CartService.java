package com.ecommerce.service;

import com.ecommerce.entity.Cart;

import java.util.List;

public interface CartService {
    
    List<Cart> getCartList(Long userId);
    
    Cart addToCart(Long userId, Long productId, Long skuId, Integer quantity);
    
    Cart updateCart(Long userId, Long cartId, Integer quantity);
    
    void deleteCart(Long userId, List<Long> cartIds);
    
    Cart updateChecked(Long userId, Long cartId, Integer checked);
    
    int getCartCount(Long userId);
    
    void clearCart(Long userId);
}
