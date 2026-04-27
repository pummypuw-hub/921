package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "risk_control")
public class RiskControl {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long userId;
    
    @Column(nullable = false)
    private Long orderId;
    
    @Column(length = 50)
    private String orderNo;
    
    @Column(length = 50)
    private String ip;
    
    @Column(length = 255)
    private String userAgent;
    
    @Column(nullable = false)
    private Integer riskLevel;
    
    @Column(length = 500)
    private String riskReason;
    
    @Column(nullable = false)
    private Integer status;
    
    @Column(length = 500)
    private String remark;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
        if (status == null) status = 0;
    }
    
    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}
