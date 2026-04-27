package com.ecommerce.repository;

import com.ecommerce.entity.Seckill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SeckillRepository extends JpaRepository<Seckill, Long> {
    
    @Query("SELECT s FROM Seckill s WHERE s.status = 1 AND s.startTime <= :now AND s.endTime >= :now ORDER BY s.sort ASC")
    List<Seckill> findActiveSeckills(@Param("now") LocalDateTime now);
    
    @Query("SELECT s FROM Seckill s WHERE s.id = :id AND s.status = 1 AND s.startTime <= :now AND s.endTime >= :now")
    Optional<Seckill> findActiveById(@Param("id") Long id, @Param("now") LocalDateTime now);
    
    List<Seckill> findByProductId(Long productId);
    
    @Query("SELECT s FROM Seckill s WHERE s.productId = :productId AND s.status = 1 AND s.startTime <= :now AND s.endTime >= :now")
    Optional<Seckill> findActiveByProductId(@Param("productId") Long productId, @Param("now") LocalDateTime now);
}
