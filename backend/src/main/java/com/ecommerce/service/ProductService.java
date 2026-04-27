package com.ecommerce.service;

import com.ecommerce.entity.Product;
import com.ecommerce.entity.ProductSku;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ProductService {
    
    Page<Product> getProductList(int page, int size, Long categoryId, String keyword);
    
    Product getProductById(Long id);
    
    Product createProduct(Product product);
    
    Product updateProduct(Long id, Product product);
    
    void deleteProduct(Long id);
    
    Product updateStatus(Long id, Integer status);
    
    List<ProductSku> getSkuList(Long productId);
    
    ProductSku getSkuById(Long productId, Long skuId);
    
    ProductSku createSku(Long productId, ProductSku sku);
    
    ProductSku updateSku(Long productId, Long skuId, ProductSku sku);
    
    void deleteSku(Long productId, Long skuId);
    
    List<Product> getHotProducts(int limit);
    
    List<Product> getNewProducts(int limit);
}
