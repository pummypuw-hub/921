package com.ecommerce.repository;

import com.ecommerce.entity.Logistics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LogisticsRepository extends JpaRepository<Logistics, Long> {
    
    Optional<Logistics> findByOrderId(Long orderId);
    
    Optional<Logistics> findByOrderNo(String orderNo);
    
    Optional<Logistics> findByTrackingNo(String trackingNo);
}
