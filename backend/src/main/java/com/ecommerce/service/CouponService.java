package com.ecommerce.service;

import com.ecommerce.entity.Coupon;
import org.springframework.data.domain.Page;

import java.util.List;

public interface CouponService {
    
    List<Coupon> getAvailableCoupons();
    
    Page<Coupon> getCouponList(int page, int size);
    
    Coupon getCouponById(Long id);
    
    Coupon createCoupon(Coupon coupon);
    
    Coupon updateCoupon(Long id, Coupon coupon);
    
    void deleteCoupon(Long id);
    
    Coupon updateStatus(Long id, Integer status);
    
    void receiveCoupon(Long userId, Long couponId);
    
    boolean canUseCoupon(Long userId, Long couponId, java.math.BigDecimal totalAmount);
}
