package com.ecommerce.controller;

import com.ecommerce.common.Result;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderItem;
import com.ecommerce.service.OrderService;
import com.ecommerce.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {
    
    private final OrderService orderService;
    private final JwtUtil jwtUtil;
    
    @GetMapping("/list")
    public Result<Page<Order>> getOrderList(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtil.getUserId(token);
        Page<Order> orders = orderService.getUserOrderList(userId, page, size, status);
        return Result.success(orders);
    }
    
    @GetMapping("/{id}")
    public Result<Order> getOrderDetail(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long id) {
        Order order = orderService.getOrderById(id);
        return Result.success(order);
    }
    
    @GetMapping("/{id}/items")
    public Result<List<OrderItem>> getOrderItems(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long id) {
        List<OrderItem> items = orderService.getOrderItems(id);
        return Result.success(items);
    }
    
    @PostMapping("/create")
    public Result<Order> createOrder(
            @RequestHeader("Authorization") String authorization,
            @RequestBody CreateOrderRequest request) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtil.getUserId(token);
        
        Order order;
        if (request.getCartIds() != null && request.getCartIds().length > 0) {
            order = orderService.createOrder(
                    userId,
                    request.getCartIds(),
                    request.getCouponId(),
                    request.getReceiverName(),
                    request.getReceiverPhone(),
                    request.getReceiverAddress(),
                    request.getRemark()
            );
        } else {
            order = orderService.createDirectOrder(
                    userId,
                    request.getProductId(),
                    request.getSkuId(),
                    request.getQuantity(),
                    request.getCouponId(),
                    request.getReceiverName(),
                    request.getReceiverPhone(),
                    request.getReceiverAddress(),
                    request.getRemark()
            );
        }
        
        return Result.success("订单创建成功", order);
    }
    
    @PutMapping("/{id}/cancel")
    public Result<Order> cancelOrder(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long id) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtil.getUserId(token);
        Order order = orderService.cancelOrder(userId, id);
        return Result.success("订单已取消", order);
    }
    
    @PostMapping("/pay")
    public Result<Order> payOrder(
            @RequestHeader("Authorization") String authorization,
            @RequestBody PayOrderRequest request) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtil.getUserId(token);
        Order order = orderService.payOrder(userId, request.getOrderId(), request.getPayType());
        return Result.success("支付成功", order);
    }
    
    @PutMapping("/{id}/confirm")
    public Result<Order> confirmReceive(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long id) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtil.getUserId(token);
        Order order = orderService.confirmReceive(userId, id);
        return Result.success("确认收货成功", order);
    }
    
    @lombok.Data
    public static class CreateOrderRequest {
        private Long[] cartIds;
        private Long productId;
        private Long skuId;
        private Integer quantity;
        private Long couponId;
        private String receiverName;
        private String receiverPhone;
        private String receiverAddress;
        private String remark;
    }
    
    @lombok.Data
    public static class PayOrderRequest {
        private Long orderId;
        private Integer payType;
    }
}
