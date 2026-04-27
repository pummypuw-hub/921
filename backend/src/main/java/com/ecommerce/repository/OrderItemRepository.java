package com.ecommerce.repository;

import com.ecommerce.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    
    List<OrderItem> findByOrderId(Long orderId);
    
    List<OrderItem> findByOrderNo(String orderNo);
    
    @Query("SELECT oi.productId, SUM(oi.quantity) as totalQty FROM OrderItem oi GROUP BY oi.productId ORDER BY totalQty DESC LIMIT :limit")
    List<Object[]> findTopProducts(@Param("limit") int limit);
}
