package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 50)
    private String orderNo;
    
    @Column(nullable = false)
    private Long userId;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal payAmount;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal freightAmount;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal discountAmount;
    
    private Long couponId;
    
    @Column(nullable = false)
    private Integer status;
    
    @Column(nullable = false)
    private Integer payType;
    
    private LocalDateTime payTime;
    
    private LocalDateTime deliveryTime;
    
    private LocalDateTime receiveTime;
    
    private LocalDateTime completeTime;
    
    @Column(length = 255)
    private String receiverName;
    
    @Column(length = 20)
    private String receiverPhone;
    
    @Column(length = 500)
    private String receiverAddress;
    
    @Column(length = 500)
    private String remark;
    
    private Long parentOrderId;
    
    private Integer orderType;
    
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
