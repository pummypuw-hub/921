package com.ecommerce.service;

import com.ecommerce.entity.Payment;

public interface PaymentService {
    
    Payment createPayment(Long orderId, Integer payType);
    
    Payment getPaymentByOrderId(Long orderId);
    
    Payment getPaymentByOrderNo(String orderNo);
    
    String createPaymentUrl(String orderNo, Integer payType);
    
    void handlePaymentCallback(String paymentNo, String callbackData);
}
