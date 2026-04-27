package com.ecommerce.controller;

import com.ecommerce.common.Result;
import com.ecommerce.entity.RiskControl;
import com.ecommerce.service.RiskControlService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/risk")
@RequiredArgsConstructor
public class AdminRiskController {
    
    private final RiskControlService riskControlService;
    
    @GetMapping("/list")
    public Result<Page<RiskControl>> getRiskList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<RiskControl> risks = riskControlService.getRiskList(page, size);
        return Result.success(risks);
    }
    
    @GetMapping("/{id}")
    public Result<RiskControl> getRiskDetail(@PathVariable Long id) {
        RiskControl risk = riskControlService.getRiskById(id);
        return Result.success(risk);
    }
    
    @PutMapping("/status")
    public Result<RiskControl> updateStatus(@RequestBody UpdateStatusRequest request) {
        RiskControl risk = riskControlService.updateStatus(request.getId(), request.getStatus(), request.getRemark());
        return Result.success("处理成功", risk);
    }
    
    @GetMapping("/pending/count")
    public Result<Long> getPendingCount() {
        long count = riskControlService.countPendingRisks();
        return Result.success(count);
    }
    
    @lombok.Data
    public static class UpdateStatusRequest {
        private Long id;
        private Integer status;
        private String remark;
    }
}
