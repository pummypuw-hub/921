package com.ecommerce.controller;

import com.ecommerce.common.Result;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.ProductSku;
import com.ecommerce.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/product")
@RequiredArgsConstructor
public class AdminProductController {
    
    private final ProductService productService;
    
    @GetMapping("/list")
    public Result<Page<Product>> getProductList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {
        Page<Product> products = productService.getProductList(page, size, categoryId, keyword);
        return Result.success(products);
    }
    
    @GetMapping("/{id}")
    public Result<Product> getProductDetail(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        return Result.success(product);
    }
    
    @PostMapping("/create")
    public Result<Product> createProduct(@RequestBody Product product) {
        Product savedProduct = productService.createProduct(product);
        return Result.success("创建成功", savedProduct);
    }
    
    @PutMapping("/update")
    public Result<Product> updateProduct(@RequestBody Product product) {
        Product updatedProduct = productService.updateProduct(product.getId(), product);
        return Result.success("更新成功", updatedProduct);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return Result.success();
    }
    
    @PutMapping("/status")
    public Result<Product> updateStatus(@RequestBody UpdateStatusRequest request) {
        Product product = productService.updateStatus(request.getId(), request.getStatus());
        return Result.success("状态更新成功", product);
    }
    
    @GetMapping("/{productId}/sku")
    public Result<List<ProductSku>> getSkuList(@PathVariable Long productId) {
        List<ProductSku> skus = productService.getSkuList(productId);
        return Result.success(skus);
    }
    
    @PostMapping("/{productId}/sku")
    public Result<ProductSku> createSku(@PathVariable Long productId, @RequestBody ProductSku sku) {
        ProductSku savedSku = productService.createSku(productId, sku);
        return Result.success("创建成功", savedSku);
    }
    
    @PutMapping("/{productId}/sku/{skuId}")
    public Result<ProductSku> updateSku(
            @PathVariable Long productId,
            @PathVariable Long skuId,
            @RequestBody ProductSku sku) {
        ProductSku updatedSku = productService.updateSku(productId, skuId, sku);
        return Result.success("更新成功", updatedSku);
    }
    
    @DeleteMapping("/{productId}/sku/{skuId}")
    public Result<Void> deleteSku(
            @PathVariable Long productId,
            @PathVariable Long skuId) {
        productService.deleteSku(productId, skuId);
        return Result.success();
    }
    
    @lombok.Data
    public static class UpdateStatusRequest {
        private Long id;
        private Integer status;
    }
}
