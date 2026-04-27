package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "seckill")
public class Seckill {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long productId;
    
    private Long skuId;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal seckillPrice;
    
    @Column(nullable = false)
    private Integer seckillStock;
    
    @Column(nullable = false)
    private Integer seckillLimit;
    
    @Column(nullable = false)
    private Integer sort;
    
    @Column(nullable = false)
    private Integer status;
    
    @Column(nullable = false)
    private LocalDateTime startTime;
    
    @Column(nullable = false)
    private LocalDateTime endTime;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
        if (status == null) status = 1;
        if (sort == null) sort = 0;
    }
    
    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}
