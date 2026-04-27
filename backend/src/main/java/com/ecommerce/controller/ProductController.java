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
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class ProductController {
    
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
    
    @GetMapping("/{productId}/sku")
    public Result<List<ProductSku>> getSkuList(@PathVariable Long productId) {
        List<ProductSku> skus = productService.getSkuList(productId);
        return Result.success(skus);
    }
    
    @GetMapping("/hot")
    public Result<List<Product>> getHotProducts(@RequestParam(defaultValue = "10") int limit) {
        List<Product> products = productService.getHotProducts(limit);
        return Result.success(products);
    }
    
    @GetMapping("/new")
    public Result<List<Product>> getNewProducts(@RequestParam(defaultValue = "10") int limit) {
        List<Product> products = productService.getNewProducts(limit);
        return Result.success(products);
    }
}
