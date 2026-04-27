package com.ecommerce.service.impl;

import com.ecommerce.entity.Coupon;
import com.ecommerce.repository.CouponRepository;
import com.ecommerce.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {
    
    private final CouponRepository couponRepository;
    
    @Override
    public List<Coupon> getAvailableCoupons() {
        return couponRepository.findAvailableCoupons(LocalDateTime.now());
    }
    
    @Override
    public Page<Coupon> getCouponList(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        return couponRepository.findAll(pageable);
    }
    
    @Override
    public Coupon getCouponById(Long id) {
        return couponRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("优惠券不存在"));
    }
    
    @Override
    @Transactional
    public Coupon createCoupon(Coupon coupon) {
        return couponRepository.save(coupon);
    }
    
    @Override
    @Transactional
    public Coupon updateCoupon(Long id, Coupon coupon) {
        Coupon existCoupon = getCouponById(id);
        
        if (coupon.getName() != null) {
            existCoupon.setName(coupon.getName());
        }
        if (coupon.getType() != null) {
            existCoupon.setType(coupon.getType());
        }
        if (coupon.getDiscount() != null) {
            existCoupon.setDiscount(coupon.getDiscount());
        }
        if (coupon.getMinAmount() != null) {
            existCoupon.setMinAmount(coupon.getMinAmount());
        }
        if (coupon.getPublishCount() != null) {
            existCoupon.setPublishCount(coupon.getPublishCount());
        }
        if (coupon.getPerLimit() != null) {
            existCoupon.setPerLimit(coupon.getPerLimit());
        }
        if (coupon.getStatus() != null) {
            existCoupon.setStatus(coupon.getStatus());
        }
        if (coupon.getStartTime() != null) {
            existCoupon.setStartTime(coupon.getStartTime());
        }
        if (coupon.getEndTime() != null) {
            existCoupon.setEndTime(coupon.getEndTime());
        }
        if (coupon.getRemark() != null) {
            existCoupon.setRemark(coupon.getRemark());
        }
        
        return couponRepository.save(existCoupon);
    }
    
    @Override
    @Transactional
    public void deleteCoupon(Long id) {
        couponRepository.deleteById(id);
    }
    
    @Override
    @Transactional
    public Coupon updateStatus(Long id, Integer status) {
        Coupon coupon = getCouponById(id);
        coupon.setStatus(status);
        return couponRepository.save(coupon);
    }
    
    @Override
    @Transactional
    public void receiveCoupon(Long userId, Long couponId) {
        Coupon coupon = couponRepository.findAvailableById(couponId, LocalDateTime.now())
                .orElseThrow(() -> new RuntimeException("优惠券不存在或已抢完"));
        
        if (coupon.getUsedCount() >= coupon.getPublishCount()) {
            throw new RuntimeException("优惠券已抢完");
        }
        
        coupon.setUsedCount(coupon.getUsedCount() + 1);
        couponRepository.save(coupon);
    }
    
    @Override
    public boolean canUseCoupon(Long userId, Long couponId, BigDecimal totalAmount) {
        Coupon coupon = couponRepository.findById(couponId)
                .orElseThrow(() -> new RuntimeException("优惠券不存在"));
        
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(coupon.getStartTime()) || now.isAfter(coupon.getEndTime())) {
            return false;
        }
        
        if (coupon.getMinAmount() != null && totalAmount.compareTo(coupon.getMinAmount()) < 0) {
            return false;
        }
        
        return true;
    }
}
