package com.ecommerce.service;

import java.util.Map;

public interface DashboardService {
    
    Map<String, Object> getSalesStats();
    
    Map<String, Object> getOrderStats();
    
    Map<String, Object> getUserStats();
    
    Map<String, Object> getProductStats();
    
    Map<String, Object> getSalesTrend(int days);
    
    Map<String, Object> getHotProducts(int limit);
    
    Map<String, Object> getCategorySales();
}
