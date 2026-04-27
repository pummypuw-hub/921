package com.ecommerce.controller;

import com.ecommerce.common.Result;
import com.ecommerce.entity.Seckill;
import com.ecommerce.service.SeckillService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/seckill")
@RequiredArgsConstructor
public class AdminSeckillController {
    
    private final SeckillService seckillService;
    
    @GetMapping("/list")
    public Result<Page<Seckill>> getSeckillList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Seckill> seckills = seckillService.getSeckillList(page, size);
        return Result.success(seckills);
    }
    
    @GetMapping("/{id}")
    public Result<Seckill> getSeckillDetail(@PathVariable Long id) {
        Seckill seckill = seckillService.getSeckillById(id);
        return Result.success(seckill);
    }
    
    @PostMapping("/create")
    public Result<Seckill> createSeckill(@RequestBody Seckill seckill) {
        Seckill savedSeckill = seckillService.createSeckill(seckill);
        return Result.success("创建成功", savedSeckill);
    }
    
    @PutMapping("/update")
    public Result<Seckill> updateSeckill(@RequestBody Seckill seckill) {
        Seckill updatedSeckill = seckillService.updateSeckill(seckill.getId(), seckill);
        return Result.success("更新成功", updatedSeckill);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteSeckill(@PathVariable Long id) {
        seckillService.deleteSeckill(id);
        return Result.success();
    }
    
    @PutMapping("/status")
    public Result<Seckill> updateStatus(@RequestBody UpdateStatusRequest request) {
        Seckill seckill = seckillService.updateStatus(request.getId(), request.getStatus());
        return Result.success("状态更新成功", seckill);
    }
    
    @lombok.Data
    public static class UpdateStatusRequest {
        private Long id;
        private Integer status;
    }
}
