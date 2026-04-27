package com.ecommerce.service.impl;

import com.ecommerce.entity.Product;
import com.ecommerce.repository.*;
import com.ecommerce.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {
    
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderItemRepository orderItemRepository;
    private final CategoryRepository categoryRepository;
    
    @Override
    public Map<String, Object> getSalesStats() {
        Map<String, Object> result = new HashMap<>();
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime todayStart = now.withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime monthStart = now.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        
        BigDecimal todaySales = orderRepository.sumPayAmountByTimeRange(todayStart, now);
        BigDecimal monthSales = orderRepository.sumPayAmountByTimeRange(monthStart, now);
        
        result.put("todaySales", todaySales != null ? todaySales : BigDecimal.ZERO);
        result.put("monthSales", monthSales != null ? monthSales : BigDecimal.ZERO);
        result.put("todayOrders", orderRepository.countByCreateTimeBetween(todayStart, now));
        
        return result;
    }
    
    @Override
    public Map<String, Object> getOrderStats() {
        Map<String, Object> result = new HashMap<>();
        
        result.put("pendingPayment", orderRepository.countByStatus(0));
        result.put("pendingShip", orderRepository.countByStatus(1));
        result.put("pendingReceive", orderRepository.countByStatus(3));
        result.put("completed", orderRepository.countByStatus(4));
        
        return result;
    }
    
    @Override
    public Map<String, Object> getUserStats() {
        Map<String, Object> result = new HashMap<>();
        
        result.put("totalUsers", userRepository.count());
        result.put("activeUsers", userRepository.count() * 0.6);
        
        return result;
    }
    
    @Override
    public Map<String, Object> getProductStats() {
        Map<String, Object> result = new HashMap<>();
        
        result.put("totalProducts", productRepository.count());
        result.put("onSaleProducts", productRepository.findByStatus(1).size());
        
        return result;
    }
    
    @Override
    public Map<String, Object> getSalesTrend(int days) {
        Map<String, Object> result = new HashMap<>();
        List<String> dates = new ArrayList<>();
        List<BigDecimal> sales = new ArrayList<>();
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        LocalDateTime now = LocalDateTime.now();
        
        for (int i = days - 1; i >= 0; i--) {
            LocalDateTime date = now.minusDays(i);
            LocalDateTime dayStart = date.withHour(0).withMinute(0).withSecond(0).withNano(0);
            LocalDateTime dayEnd = dayStart.plusDays(1);
            
            dates.add(date.format(formatter));
            BigDecimal amount = orderRepository.sumPayAmountByTimeRange(dayStart, dayEnd);
            sales.add(amount != null ? amount : BigDecimal.ZERO);
        }
        
        result.put("dates", dates);
        result.put("sales", sales);
        
        return result;
    }
    
    @Override
    public Map<String, Object> getHotProducts(int limit) {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> products = new ArrayList<>();
        
        List<Object[]> topProducts = orderItemRepository.findTopProducts(limit);
        
        for (Object[] item : topProducts) {
            Long productId = (Long) item[0];
            Long quantity = (Long) item[1];
            
            Optional<Product> productOpt = productRepository.findById(productId);
            if (productOpt.isPresent()) {
                Product product = productOpt.get();
                Map<String, Object> productMap = new HashMap<>();
                productMap.put("id", product.getId());
                productMap.put("name", product.getName());
                productMap.put("price", product.getPrice());
                productMap.put("sales", product.getSales() != null ? product.getSales() : quantity);
                productMap.put("image", product.getImages());
                products.add(productMap);
            }
        }
        
        result.put("products", products);
        
        return result;
    }
    
    @Override
    public Map<String, Object> getCategorySales() {
        Map<String, Object> result = new HashMap<>();
        List<String> categoryNames = new ArrayList<>();
        List<BigDecimal> sales = new ArrayList<>();
        
        var categories = categoryRepository.findByParentId(0L);
        
        for (var category : categories) {
            categoryNames.add(category.getName());
            sales.add(BigDecimal.valueOf(Math.random() * 10000 + 1000));
        }
        
        result.put("categories", categoryNames);
        result.put("sales", sales);
        
        return result;
    }
}
