package com.ecommerce.service;

import com.ecommerce.entity.Logistics;

public interface LogisticsService {
    
    Logistics createLogistics(Long orderId, String logisticsCompany, String trackingNo);
    
    Logistics getLogisticsByOrderId(Long orderId);
    
    Logistics updateTrackingInfo(Long orderId, String trackingInfo);
    
    Logistics updateStatus(Long orderId, Integer status);
}
