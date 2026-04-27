package com.ecommerce.service.impl;

import com.ecommerce.entity.*;
import com.ecommerce.repository.*;
import com.ecommerce.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final ProductSkuRepository productSkuRepository;
    private final CouponRepository couponRepository;
    private final LogisticsRepository logisticsRepository;
    private final PaymentRepository paymentRepository;
    
    private final Random random = new Random();
    
    @Override
    public Page<Order> getUserOrderList(Long userId, int page, int size, Integer status) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        
        if (status != null) {
            return orderRepository.findAll((root, query, cb) -> {
                return cb.and(
                    cb.equal(root.get("userId"), userId),
                    cb.equal(root.get("status"), status)
                );
            }, pageable);
        }
        
        return orderRepository.findAll((root, query, cb) -> {
            return cb.equal(root.get("userId"), userId);
        }, pageable);
    }
    
    @Override
    public Page<Order> getAdminOrderList(int page, int size, Integer status) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        
        if (status != null) {
            return orderRepository.findAll((root, query, cb) -> {
                return cb.equal(root.get("status"), status);
            }, pageable);
        }
        
        return orderRepository.findAll(pageable);
    }
    
    @Override
    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
    }
    
    @Override
    public Order getOrderByOrderNo(String orderNo) {
        return orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
    }
    
    @Override
    @Transactional
    public Order createOrder(Long userId, Long[] cartIds, Long couponId, String receiverName, String receiverPhone, String receiverAddress, String remark) {
        List<Cart> carts = cartRepository.findAllById(List.of(cartIds));
        
        if (carts.isEmpty()) {
            throw new RuntimeException("购物车项为空");
        }
        
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        for (Cart cart : carts) {
            if (!cart.getUserId().equals(userId)) {
                throw new RuntimeException("无权操作此购物车项");
            }
            
            Product product = productRepository.findById(cart.getProductId())
                    .orElseThrow(() -> new RuntimeException("商品不存在"));
            
            if (product.getStatus() != 1) {
                throw new RuntimeException("商品已下架：" + product.getName());
            }
            
            OrderItem item = new OrderItem();
            item.setProductId(cart.getProductId());
            item.setSkuId(cart.getSkuId());
            item.setProductName(product.getName());
            item.setProductImage(product.getImages());
            item.setSpecs(cart.getSpecs());
            item.setQuantity(cart.getQuantity());
            item.setPrice(cart.getPrice());
            item.setTotalAmount(cart.getPrice().multiply(BigDecimal.valueOf(cart.getQuantity())));
            
            orderItems.add(item);
            totalAmount = totalAmount.add(item.getTotalAmount());
        }
        
        BigDecimal discountAmount = BigDecimal.ZERO;
        if (couponId != null) {
            Coupon coupon = couponRepository.findById(couponId)
                    .orElseThrow(() -> new RuntimeException("优惠券不存在"));
            
            if (coupon.getMinAmount() != null && totalAmount.compareTo(coupon.getMinAmount()) < 0) {
                throw new RuntimeException("不满足优惠券使用条件");
            }
            
            if (coupon.getType() == 1) {
                discountAmount = coupon.getDiscount();
            } else if (coupon.getType() == 2) {
                discountAmount = totalAmount.multiply(coupon.getDiscount()).multiply(BigDecimal.valueOf(0.1));
            }
        }
        
        BigDecimal payAmount = totalAmount.subtract(discountAmount);
        if (payAmount.compareTo(BigDecimal.ZERO) < 0) {
            payAmount = BigDecimal.ZERO;
        }
        
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setPayAmount(payAmount);
        order.setFreightAmount(BigDecimal.ZERO);
        order.setDiscountAmount(discountAmount);
        order.setCouponId(couponId);
        order.setStatus(0);
        order.setPayType(1);
        order.setReceiverName(receiverName);
        order.setReceiverPhone(receiverPhone);
        order.setReceiverAddress(receiverAddress);
        order.setRemark(remark);
        order.setOrderType(0);
        
        Order savedOrder = orderRepository.save(order);
        
        for (OrderItem item : orderItems) {
            item.setOrderId(savedOrder.getId());
            item.setOrderNo(savedOrder.getOrderNo());
            orderItemRepository.save(item);
        }
        
        cartRepository.deleteAllById(List.of(cartIds));
        
        return savedOrder;
    }
    
    @Override
    @Transactional
    public Order createDirectOrder(Long userId, Long productId, Long skuId, Integer quantity, Long couponId, String receiverName, String receiverPhone, String receiverAddress, String remark) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("商品不存在"));
        
        if (product.getStatus() != 1) {
            throw new RuntimeException("商品已下架");
        }
        
        BigDecimal price = product.getPrice();
        String specs = null;
        
        if (skuId != null) {
            ProductSku sku = productSkuRepository.findById(skuId)
                    .orElseThrow(() -> new RuntimeException("SKU不存在"));
            price = sku.getPrice();
            specs = sku.getSpecs();
        }
        
        BigDecimal totalAmount = price.multiply(BigDecimal.valueOf(quantity));
        BigDecimal discountAmount = BigDecimal.ZERO;
        
        if (couponId != null) {
            Coupon coupon = couponRepository.findById(couponId)
                    .orElseThrow(() -> new RuntimeException("优惠券不存在"));
            
            if (coupon.getMinAmount() != null && totalAmount.compareTo(coupon.getMinAmount()) < 0) {
                throw new RuntimeException("不满足优惠券使用条件");
            }
            
            if (coupon.getType() == 1) {
                discountAmount = coupon.getDiscount();
            } else if (coupon.getType() == 2) {
                discountAmount = totalAmount.multiply(coupon.getDiscount()).multiply(BigDecimal.valueOf(0.1));
            }
        }
        
        BigDecimal payAmount = totalAmount.subtract(discountAmount);
        if (payAmount.compareTo(BigDecimal.ZERO) < 0) {
            payAmount = BigDecimal.ZERO;
        }
        
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setPayAmount(payAmount);
        order.setFreightAmount(BigDecimal.ZERO);
        order.setDiscountAmount(discountAmount);
        order.setCouponId(couponId);
        order.setStatus(0);
        order.setPayType(1);
        order.setReceiverName(receiverName);
        order.setReceiverPhone(receiverPhone);
        order.setReceiverAddress(receiverAddress);
        order.setRemark(remark);
        order.setOrderType(0);
        
        Order savedOrder = orderRepository.save(order);
        
        OrderItem item = new OrderItem();
        item.setOrderId(savedOrder.getId());
        item.setOrderNo(savedOrder.getOrderNo());
        item.setProductId(productId);
        item.setSkuId(skuId);
        item.setProductName(product.getName());
        item.setProductImage(product.getImages());
        item.setSpecs(specs);
        item.setQuantity(quantity);
        item.setPrice(price);
        item.setTotalAmount(totalAmount);
        orderItemRepository.save(item);
        
        return savedOrder;
    }
    
    @Override
    @Transactional
    public Order cancelOrder(Long userId, Long orderId) {
        Order order = getOrderById(orderId);
        
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此订单");
        }
        
        if (order.getStatus() != 0) {
            throw new RuntimeException("订单状态不允许取消");
        }
        
        order.setStatus(6);
        return orderRepository.save(order);
    }
    
    @Override
    @Transactional
    public Order payOrder(Long userId, Long orderId, Integer payType) {
        Order order = getOrderById(orderId);
        
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此订单");
        }
        
        if (order.getStatus() != 0) {
            throw new RuntimeException("订单状态不允许支付");
        }
        
        order.setStatus(1);
        order.setPayType(payType);
        order.setPayTime(LocalDateTime.now());
        
        Payment payment = new Payment();
        payment.setOrderId(order.getId());
        payment.setOrderNo(order.getOrderNo());
        payment.setPaymentNo("PAY" + System.currentTimeMillis());
        payment.setAmount(order.getPayAmount());
        payment.setPayType(payType);
        payment.setStatus(1);
        payment.setPayTime(LocalDateTime.now());
        paymentRepository.save(payment);
        
        return orderRepository.save(order);
    }
    
    @Override
    @Transactional
    public Order confirmReceive(Long userId, Long orderId) {
        Order order = getOrderById(orderId);
        
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此订单");
        }
        
        if (order.getStatus() != 3) {
            throw new RuntimeException("订单状态不允许确认收货");
        }
        
        order.setStatus(4);
        order.setReceiveTime(LocalDateTime.now());
        order.setCompleteTime(LocalDateTime.now());
        
        return orderRepository.save(order);
    }
    
    @Override
    @Transactional
    public Order shipOrder(Long orderId, String logisticsCompany, String trackingNo) {
        Order order = getOrderById(orderId);
        
        if (order.getStatus() != 2) {
            throw new RuntimeException("订单状态不允许发货");
        }
        
        order.setStatus(3);
        order.setDeliveryTime(LocalDateTime.now());
        
        Logistics logistics = new Logistics();
        logistics.setOrderId(order.getId());
        logistics.setOrderNo(order.getOrderNo());
        logistics.setLogisticsCompany(logisticsCompany);
        logistics.setTrackingNo(trackingNo);
        logistics.setStatus(1);
        logisticsRepository.save(logistics);
        
        return orderRepository.save(order);
    }
    
    @Override
    @Transactional
    public Order updateOrderStatus(Long orderId, Integer status) {
        Order order = getOrderById(orderId);
        order.setStatus(status);
        return orderRepository.save(order);
    }
    
    @Override
    public List<OrderItem> getOrderItems(Long orderId) {
        return orderItemRepository.findByOrderId(orderId);
    }
    
    private String generateOrderNo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");
        String timestamp = LocalDateTime.now().format(formatter);
        int randomNum = random.nextInt(9000) + 1000;
        return "ORD" + timestamp + randomNum;
    }
}
