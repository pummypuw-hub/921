package com.ecommerce.service.impl;

import com.ecommerce.entity.Cart;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.ProductSku;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.ProductSkuRepository;
import com.ecommerce.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {
    
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final ProductSkuRepository productSkuRepository;
    
    @Override
    public List<Cart> getCartList(Long userId) {
        return cartRepository.findByUserId(userId);
    }
    
    @Override
    @Transactional
    public Cart addToCart(Long userId, Long productId, Long skuId, Integer quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("商品不存在"));
        
        if (product.getStatus() != 1) {
            throw new RuntimeException("商品已下架");
        }
        
        Optional<Cart> existCart = cartRepository.findByUserIdAndProductIdAndSkuId(userId, productId, skuId);
        
        if (existCart.isPresent()) {
            Cart cart = existCart.get();
            cart.setQuantity(cart.getQuantity() + quantity);
            return cartRepository.save(cart);
        } else {
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setProductId(productId);
            cart.setSkuId(skuId);
            cart.setQuantity(quantity);
            cart.setChecked(1);
            
            if (skuId != null) {
                ProductSku sku = productSkuRepository.findById(skuId)
                        .orElseThrow(() -> new RuntimeException("SKU不存在"));
                cart.setPrice(sku.getPrice());
                cart.setSpecs(sku.getSpecs());
            } else {
                cart.setPrice(product.getPrice());
            }
            
            return cartRepository.save(cart);
        }
    }
    
    @Override
    @Transactional
    public Cart updateCart(Long userId, Long cartId, Integer quantity) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new RuntimeException("购物车项不存在"));
        
        if (!cart.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此购物车项");
        }
        
        cart.setQuantity(quantity);
        return cartRepository.save(cart);
    }
    
    @Override
    @Transactional
    public void deleteCart(Long userId, List<Long> cartIds) {
        cartRepository.deleteByUserIdAndIdIn(userId, cartIds);
    }
    
    @Override
    @Transactional
    public Cart updateChecked(Long userId, Long cartId, Integer checked) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new RuntimeException("购物车项不存在"));
        
        if (!cart.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此购物车项");
        }
        
        cart.setChecked(checked);
        return cartRepository.save(cart);
    }
    
    @Override
    public int getCartCount(Long userId) {
        return cartRepository.countByUserId(userId);
    }
    
    @Override
    @Transactional
    public void clearCart(Long userId) {
        cartRepository.deleteByUserId(userId);
    }
}
