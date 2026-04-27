package com.ecommerce.service;

import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderItem;
import org.springframework.data.domain.Page;

import java.util.List;

public interface OrderService {
    
    Page<Order> getUserOrderList(Long userId, int page, int size, Integer status);
    
    Page<Order> getAdminOrderList(int page, int size, Integer status);
    
    Order getOrderById(Long id);
    
    Order getOrderByOrderNo(String orderNo);
    
    Order createOrder(Long userId, Long[] cartIds, Long couponId, String receiverName, String receiverPhone, String receiverAddress, String remark);
    
    Order createDirectOrder(Long userId, Long productId, Long skuId, Integer quantity, Long couponId, String receiverName, String receiverPhone, String receiverAddress, String remark);
    
    Order cancelOrder(Long userId, Long orderId);
    
    Order payOrder(Long userId, Long orderId, Integer payType);
    
    Order confirmReceive(Long userId, Long orderId);
    
    Order shipOrder(Long orderId, String logisticsCompany, String trackingNo);
    
    Order updateOrderStatus(Long orderId, Integer status);
    
    List<OrderItem> getOrderItems(Long orderId);
}
