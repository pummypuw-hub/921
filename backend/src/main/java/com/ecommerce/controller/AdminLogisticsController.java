package com.ecommerce.controller;

import com.ecommerce.common.Result;
import com.ecommerce.entity.Logistics;
import com.ecommerce.service.LogisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/logistics")
@RequiredArgsConstructor
public class AdminLogisticsController {
    
    private final LogisticsService logisticsService;
    
    @GetMapping("/order/{orderId}")
    public Result<Logistics> getLogisticsByOrderId(@PathVariable Long orderId) {
        Logistics logistics = logisticsService.getLogisticsByOrderId(orderId);
        return Result.success(logistics);
    }
    
    @PutMapping("/tracking")
    public Result<Logistics> updateTrackingInfo(@RequestBody UpdateTrackingRequest request) {
        Logistics logistics = logisticsService.updateTrackingInfo(request.getOrderId(), request.getTrackingInfo());
        return Result.success("更新成功", logistics);
    }
    
    @PutMapping("/status")
    public Result<Logistics> updateStatus(@RequestBody UpdateStatusRequest request) {
        Logistics logistics = logisticsService.updateStatus(request.getOrderId(), request.getStatus());
        return Result.success("状态更新成功", logistics);
    }
    
    @lombok.Data
    public static class UpdateTrackingRequest {
        private Long orderId;
        private String trackingInfo;
    }
    
    @lombok.Data
    public static class UpdateStatusRequest {
        private Long orderId;
        private Integer status;
    }
}
