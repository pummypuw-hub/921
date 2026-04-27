package com.ecommerce.controller;

import com.ecommerce.common.Result;
import com.ecommerce.entity.Seckill;
import com.ecommerce.service.SeckillService;
import com.ecommerce.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/seckill")
@RequiredArgsConstructor
public class SeckillController {
    
    private final SeckillService seckillService;
    private final JwtUtil jwtUtil;
    
    @GetMapping("/list")
    public Result<List<Seckill>> getActiveSeckills() {
        List<Seckill> seckills = seckillService.getActiveSeckills();
        return Result.success(seckills);
    }
    
    @GetMapping("/{id}")
    public Result<Seckill> getSeckillDetail(@PathVariable Long id) {
        Seckill seckill = seckillService.getActiveSeckillById(id);
        return Result.success(seckill);
    }
    
    @PostMapping("/purchase")
    public Result<String> purchase(
            @RequestHeader("Authorization") String authorization,
            @RequestBody PurchaseRequest request) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtil.getUserId(token);
        
        String orderNo = seckillService.purchase(userId, request.getSeckillId(), request.getQuantity());
        return Result.success("秒杀成功", orderNo);
    }
    
    @lombok.Data
    public static class PurchaseRequest {
        private Long seckillId;
        private Integer quantity;
    }
}
