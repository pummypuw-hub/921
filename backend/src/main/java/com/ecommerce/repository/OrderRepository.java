package com.ecommerce.repository;

import com.ecommerce.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    List<Order> findByUserIdOrderByCreateTimeDesc(Long userId);
    
    List<Order> findByUserIdAndStatusOrderByCreateTimeDesc(Long userId, Integer status);
    
    Optional<Order> findByOrderNo(String orderNo);
    
    List<Order> findByStatus(Integer status);
    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = :status")
    long countByStatus(@Param("status") Integer status);
    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.createTime >= :startTime AND o.createTime < :endTime")
    long countByCreateTimeBetween(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    @Query("SELECT SUM(o.payAmount) FROM Order o WHERE o.status >= 2 AND o.payTime >= :startTime AND o.payTime < :endTime")
    java.math.BigDecimal sumPayAmountByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
}
