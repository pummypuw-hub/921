package com.ecommerce.service.impl;

import com.ecommerce.entity.RiskControl;
import com.ecommerce.repository.RiskControlRepository;
import com.ecommerce.service.RiskControlService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RiskControlServiceImpl implements RiskControlService {
    
    private final RiskControlRepository riskControlRepository;
    
    @Override
    public Page<RiskControl> getRiskList(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        return riskControlRepository.findAll(pageable);
    }
    
    @Override
    @Transactional
    public RiskControl createRiskRecord(Long userId, Long orderId, String orderNo, String ip, String userAgent, Integer riskLevel, String riskReason) {
        RiskControl riskControl = new RiskControl();
        riskControl.setUserId(userId);
        riskControl.setOrderId(orderId);
        riskControl.setOrderNo(orderNo);
        riskControl.setIp(ip);
        riskControl.setUserAgent(userAgent);
        riskControl.setRiskLevel(riskLevel);
        riskControl.setRiskReason(riskReason);
        riskControl.setStatus(0);
        
        return riskControlRepository.save(riskControl);
    }
    
    @Override
    public RiskControl getRiskById(Long id) {
        return riskControlRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("风控记录不存在"));
    }
    
    @Override
    @Transactional
    public RiskControl updateStatus(Long id, Integer status, String remark) {
        RiskControl riskControl = getRiskById(id);
        riskControl.setStatus(status);
        if (remark != null) {
            riskControl.setRemark(remark);
        }
        return riskControlRepository.save(riskControl);
    }
    
    @Override
    public boolean checkHighRisk(Long userId, String ip, String userAgent) {
        LocalDateTime startTime = LocalDateTime.now().minusHours(24);
        long riskCount = riskControlRepository.countRiskRecordsByUserAndTime(userId, startTime);
        return riskCount >= 3;
    }
    
    @Override
    public long countPendingRisks() {
        return riskControlRepository.findPendingRisks().size();
    }
}
