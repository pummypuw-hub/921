package com.ecommerce.controller;

import com.ecommerce.common.Result;
import com.ecommerce.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    
    private final DashboardService dashboardService;
    
    @GetMapping("/sales")
    public Result<Map<String, Object>> getSalesStats() {
        Map<String, Object> stats = dashboardService.getSalesStats();
        return Result.success(stats);
    }
    
    @GetMapping("/orders")
    public Result<Map<String, Object>> getOrderStats() {
        Map<String, Object> stats = dashboardService.getOrderStats();
        return Result.success(stats);
    }
    
    @GetMapping("/users")
    public Result<Map<String, Object>> getUserStats() {
        Map<String, Object> stats = dashboardService.getUserStats();
        return Result.success(stats);
    }
    
    @GetMapping("/products")
    public Result<Map<String, Object>> getProductStats() {
        Map<String, Object> stats = dashboardService.getProductStats();
        return Result.success(stats);
    }
    
    @GetMapping("/sales-trend")
    public Result<Map<String, Object>> getSalesTrend(@RequestParam(defaultValue = "7") int days) {
        Map<String, Object> trend = dashboardService.getSalesTrend(days);
        return Result.success(trend);
    }
    
    @GetMapping("/hot-products")
    public Result<Map<String, Object>> getHotProducts(@RequestParam(defaultValue = "10") int limit) {
        Map<String, Object> products = dashboardService.getHotProducts(limit);
        return Result.success(products);
    }
    
    @GetMapping("/category-sales")
    public Result<Map<String, Object>> getCategorySales() {
        Map<String, Object> sales = dashboardService.getCategorySales();
        return Result.success(sales);
    }
}
