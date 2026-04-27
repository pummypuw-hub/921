package com.ecommerce.controller;

import com.ecommerce.common.Result;
import com.ecommerce.entity.Coupon;
import com.ecommerce.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/coupon")
@RequiredArgsConstructor
public class AdminCouponController {
    
    private final CouponService couponService;
    
    @GetMapping("/list")
    public Result<Page<Coupon>> getCouponList(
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
    
    @PostMapping("/create")
    public Result<Coupon> createCoupon(@RequestBody Coupon coupon) {
        Coupon savedCoupon = couponService.createCoupon(coupon);
        return Result.success("创建成功", savedCoupon);
    }
    
    @PutMapping("/update")
    public Result<Coupon> updateCoupon(@RequestBody Coupon coupon) {
        Coupon updatedCoupon = couponService.updateCoupon(coupon.getId(), coupon);
        return Result.success("更新成功", updatedCoupon);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteCoupon(@PathVariable Long id) {
        couponService.deleteCoupon(id);
        return Result.success();
    }
    
    @PutMapping("/status")
    public Result<Coupon> updateStatus(@RequestBody UpdateStatusRequest request) {
        Coupon coupon = couponService.updateStatus(request.getId(), request.getStatus());
        return Result.success("状态更新成功", coupon);
    }
    
    @lombok.Data
    public static class UpdateStatusRequest {
        private Long id;
        private Integer status;
    }
}
