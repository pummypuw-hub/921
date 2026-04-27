package com.ecommerce.repository;

import com.ecommerce.entity.RiskControl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RiskControlRepository extends JpaRepository<RiskControl, Long> {
    
    List<RiskControl> findByUserId(Long userId);
    
    List<RiskControl> findByOrderId(Long orderId);
    
    @Query("SELECT COUNT(r) FROM RiskControl r WHERE r.userId = :userId AND r.riskLevel > 0 AND r.createTime >= :startTime")
    long countRiskRecordsByUserAndTime(@Param("userId") Long userId, @Param("startTime") LocalDateTime startTime);
    
    @Query("SELECT r FROM RiskControl r WHERE r.status = 0 ORDER BY r.createTime DESC")
    List<RiskControl> findPendingRisks();
}
