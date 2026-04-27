package com.ecommerce.repository;

import com.ecommerce.entity.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CouponRepository extends JpaRepository<Coupon, Long> {
    
    @Query("SELECT c FROM Coupon c WHERE c.status = 1 AND c.startTime <= :now AND c.endTime >= :now AND c.publishCount > c.usedCount ORDER BY c.createTime DESC")
    List<Coupon> findAvailableCoupons(@Param("now") LocalDateTime now);
    
    @Query("SELECT c FROM Coupon c WHERE c.id = :id AND c.status = 1 AND c.startTime <= :now AND c.endTime >= :now AND c.publishCount > c.usedCount")
    java.util.Optional<Coupon> findAvailableById(@Param("id") Long id, @Param("now") LocalDateTime now);
}
