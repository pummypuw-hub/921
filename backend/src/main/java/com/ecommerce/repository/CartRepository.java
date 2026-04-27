package com.ecommerce.repository;

import com.ecommerce.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {
    
    List<Cart> findByUserId(Long userId);
    
    Optional<Cart> findByUserIdAndProductIdAndSkuId(Long userId, Long productId, Long skuId);
    
    void deleteByUserId(Long userId);
    
    void deleteByUserIdAndIdIn(Long userId, List<Long> ids);
    
    int countByUserId(Long userId);
}
