package com.ecommerce.service.impl;

import com.ecommerce.entity.Payment;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.PaymentRepository;
import com.ecommerce.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {
    
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    
    @Override
    @Transactional
    public Payment createPayment(Long orderId, Integer payType) {
        var order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        
        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setOrderNo(order.getOrderNo());
        payment.setPaymentNo("PAY" + System.currentTimeMillis());
        payment.setAmount(order.getPayAmount());
        payment.setPayType(payType);
        payment.setStatus(0);
        
        return paymentRepository.save(payment);
    }
    
    @Override
    public Payment getPaymentByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("支付记录不存在"));
    }
    
    @Override
    public Payment getPaymentByOrderNo(String orderNo) {
        return paymentRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new RuntimeException("支付记录不存在"));
    }
    
    @Override
    public String createPaymentUrl(String orderNo, Integer payType) {
        var order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        
        return String.format("/api/payment/mock?orderNo=%s&payType=%d", orderNo, payType);
    }
    
    @Override
    @Transactional
    public void handlePaymentCallback(String paymentNo, String callbackData) {
        Payment payment = paymentRepository.findByPaymentNo(paymentNo)
                .orElseThrow(() -> new RuntimeException("支付记录不存在"));
        
        if (payment.getStatus() != 0) {
            throw new RuntimeException("支付状态已变更");
        }
        
        payment.setStatus(1);
        payment.setPayTime(LocalDateTime.now());
        payment.setCallbackData(callbackData);
        paymentRepository.save(payment);
        
        var order = orderRepository.findByOrderNo(payment.getOrderNo()).orElse(null);
        if (order != null) {
            order.setStatus(1);
            order.setPayTime(LocalDateTime.now());
            orderRepository.save(order);
        }
    }
}
