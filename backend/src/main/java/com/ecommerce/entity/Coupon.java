package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "coupon")
public class Coupon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 100)
    private String name;
    
    @Column(nullable = false)
    private Integer type;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal discount;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal minAmount;
    
    @Column(nullable = false)
    private Integer publishCount;
    
    @Column(nullable = false)
    private Integer usedCount;
    
    @Column(nullable = false)
    private Integer perLimit;
    
    @Column(nullable = false)
    private Integer status;
    
    @Column(nullable = false)
    private LocalDateTime startTime;
    
    @Column(nullable = false)
    private LocalDateTime endTime;
    
    @Column(length = 500)
    private String remark;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
        if (status == null) status = 1;
        if (publishCount == null) publishCount = 0;
        if (usedCount == null) usedCount = 0;
    }
    
    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}
