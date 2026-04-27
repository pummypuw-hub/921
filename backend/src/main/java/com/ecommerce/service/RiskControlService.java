package com.ecommerce.service;

import com.ecommerce.entity.RiskControl;
import org.springframework.data.domain.Page;

public interface RiskControlService {
    
    Page<RiskControl> getRiskList(int page, int size);
    
    RiskControl createRiskRecord(Long userId, Long orderId, String orderNo, String ip, String userAgent, Integer riskLevel, String riskReason);
    
    RiskControl getRiskById(Long id);
    
    RiskControl updateStatus(Long id, Integer status, String remark);
    
    boolean checkHighRisk(Long userId, String ip, String userAgent);
    
    long countPendingRisks();
}
