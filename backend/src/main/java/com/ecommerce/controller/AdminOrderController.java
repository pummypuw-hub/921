package com.ecommerce.controller;

import com.ecommerce.common.Result;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderItem;
import com.ecommerce.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/order")
@RequiredArgsConstructor
public class AdminOrderController {
    
    private final OrderService orderService;
    
    @GetMapping("/list")
    public Result<Page<Order>> getOrderList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status) {
        Page<Order> orders = orderService.getAdminOrderList(page, size, status);
        return Result.success(orders);
    }
    
    @GetMapping("/{id}")
    public Result<Order> getOrderDetail(@PathVariable Long id) {
        Order order = orderService.getOrderById(id);
        return Result.success(order);
    }
    
    @GetMapping("/{id}/items")
    public Result<List<OrderItem>> getOrderItems(@PathVariable Long id) {
        List<OrderItem> items = orderService.getOrderItems(id);
        return Result.success(items);
    }
    
    @PutMapping("/status")
    public Result<Order> updateStatus(@RequestBody UpdateStatusRequest request) {
        Order order = orderService.updateOrderStatus(request.getId(), request.getStatus());
        return Result.success("状态更新成功", order);
    }
    
    @PostMapping("/ship")
    public Result<Order> shipOrder(@RequestBody ShipRequest request) {
        Order order = orderService.shipOrder(
                request.getOrderId(),
                request.getLogisticsCompany(),
                request.getTrackingNo()
        );
        return Result.success("发货成功", order);
    }
    
    @lombok.Data
    public static class UpdateStatusRequest {
        private Long id;
        private Integer status;
    }
    
    @lombok.Data
    public static class ShipRequest {
        private Long orderId;
        private String logisticsCompany;
        private String trackingNo;
    }
}
