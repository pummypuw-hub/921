package com.ecommerce.service;

import com.ecommerce.entity.Seckill;
import org.springframework.data.domain.Page;

import java.util.List;

public interface SeckillService {
    
    List<Seckill> getActiveSeckills();
    
    Seckill getSeckillById(Long id);
    
    Seckill getActiveSeckillById(Long id);
    
    Page<Seckill> getSeckillList(int page, int size);
    
    Seckill createSeckill(Seckill seckill);
    
    Seckill updateSeckill(Long id, Seckill seckill);
    
    void deleteSeckill(Long id);
    
    Seckill updateStatus(Long id, Integer status);
    
    String purchase(Long userId, Long seckillId, Integer quantity);
}
