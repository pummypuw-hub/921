package com.ecommerce.controller;

import com.ecommerce.common.Result;
import com.ecommerce.entity.Coupon;
import com.ecommerce.service.CouponService;
import com.ecommerce.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coupon")
@RequiredArgsConstructor
public class CouponController {
    
    private final CouponService couponService;
    private final JwtUtil jwtUtil;
    
    @GetMapping("/list")
    public Result<List<Coupon>> getAvailableCoupons() {
        List<Coupon> coupons = couponService.getAvailableCoupons();
        return Result.success(coupons);
    }
    
    @GetMapping("/my")
    public Result<Page<Coupon>> getMyCoupons(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Coupon> coupons = couponService.getCouponList(page, size);
        return Result.success(coupons);
    }
    
    @GetMapping("/{id}")
    public Result<Coupon> getCouponDetail(@PathVariable Long id) {
        Coupon coupon = couponService.getCouponById(id);
        return Result.success(coupon);
    }
    
    @PostMapping("/receive/{id}")
    public Result<Void> receiveCoupon(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long id) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtil.getUserId(token);
        couponService.receiveCoupon(userId, id);
        return Result.success();
    }
}
