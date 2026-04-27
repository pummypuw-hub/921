package com.ecommerce.service.impl;

import com.ecommerce.entity.Logistics;
import com.ecommerce.repository.LogisticsRepository;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.service.LogisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LogisticsServiceImpl implements LogisticsService {
    
    private final LogisticsRepository logisticsRepository;
    private final OrderRepository orderRepository;
    
    @Override
    @Transactional
    public Logistics createLogistics(Long orderId, String logisticsCompany, String trackingNo) {
        var order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        
        Logistics logistics = new Logistics();
        logistics.setOrderId(orderId);
        logistics.setOrderNo(order.getOrderNo());
        logistics.setLogisticsCompany(logisticsCompany);
        logistics.setTrackingNo(trackingNo);
        logistics.setStatus(1);
        
        return logisticsRepository.save(logistics);
    }
    
    @Override
    public Logistics getLogisticsByOrderId(Long orderId) {
        return logisticsRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("物流信息不存在"));
    }
    
    @Override
    @Transactional
    public Logistics updateTrackingInfo(Long orderId, String trackingInfo) {
        Logistics logistics = getLogisticsByOrderId(orderId);
        logistics.setTrackingInfo(trackingInfo);
        return logisticsRepository.save(logistics);
    }
    
    @Override
    @Transactional
    public Logistics updateStatus(Long orderId, Integer status) {
        Logistics logistics = getLogisticsByOrderId(orderId);
        logistics.setStatus(status);
        return logisticsRepository.save(logistics);
    }
}
