package com.ecommerce.service.impl;

import com.ecommerce.entity.Product;
import com.ecommerce.entity.ProductSku;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.ProductSkuRepository;
import com.ecommerce.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    
    private final ProductRepository productRepository;
    private final ProductSkuRepository productSkuRepository;
    
    @Override
    public Page<Product> getProductList(int page, int size, Long categoryId, String keyword) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        
        if (categoryId != null) {
            return productRepository.findAll((root, query, cb) -> {
                var predicates = cb.conjunction();
                predicates = cb.and(predicates, cb.equal(root.get("categoryId"), categoryId));
                if (keyword != null && !keyword.isEmpty()) {
                    predicates = cb.and(predicates, cb.or(
                        cb.like(root.get("name"), "%" + keyword + "%"),
                        cb.like(root.get("description"), "%" + keyword + "%")
                    ));
                }
                return predicates;
            }, pageable);
        }
        
        if (keyword != null && !keyword.isEmpty()) {
            return productRepository.findAll((root, query, cb) -> {
                return cb.or(
                    cb.like(root.get("name"), "%" + keyword + "%"),
                    cb.like(root.get("description"), "%" + keyword + "%")
                );
            }, pageable);
        }
        
        return productRepository.findAll(pageable);
    }
    
    @Override
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("商品不存在"));
    }
    
    @Override
    @Transactional
    public Product createProduct(Product product) {
        return productRepository.save(product);
    }
    
    @Override
    @Transactional
    public Product updateProduct(Long id, Product product) {
        Product existProduct = getProductById(id);
        
        if (product.getName() != null) {
            existProduct.setName(product.getName());
        }
        if (product.getDescription() != null) {
            existProduct.setDescription(product.getDescription());
        }
        if (product.getImages() != null) {
            existProduct.setImages(product.getImages());
        }
        if (product.getPrice() != null) {
            existProduct.setPrice(product.getPrice());
        }
        if (product.getOriginalPrice() != null) {
            existProduct.setOriginalPrice(product.getOriginalPrice());
        }
        if (product.getStock() != null) {
            existProduct.setStock(product.getStock());
        }
        if (product.getCategoryId() != null) {
            existProduct.setCategoryId(product.getCategoryId());
        }
        if (product.getStatus() != null) {
            existProduct.setStatus(product.getStatus());
        }
        
        return productRepository.save(existProduct);
    }
    
    @Override
    @Transactional
    public void deleteProduct(Long id) {
        productSkuRepository.deleteByProductId(id);
        productRepository.deleteById(id);
    }
    
    @Override
    @Transactional
    public Product updateStatus(Long id, Integer status) {
        Product product = getProductById(id);
        product.setStatus(status);
        return productRepository.save(product);
    }
    
    @Override
    public List<ProductSku> getSkuList(Long productId) {
        return productSkuRepository.findByProductId(productId);
    }
    
    @Override
    public ProductSku getSkuById(Long productId, Long skuId) {
        return productSkuRepository.findByProductIdAndId(productId, skuId)
                .orElseThrow(() -> new RuntimeException("SKU不存在"));
    }
    
    @Override
    @Transactional
    public ProductSku createSku(Long productId, ProductSku sku) {
        Product product = getProductById(productId);
        sku.setProductId(productId);
        sku.setSkuCode("SKU" + System.currentTimeMillis());
        return productSkuRepository.save(sku);
    }
    
    @Override
    @Transactional
    public ProductSku updateSku(Long productId, Long skuId, ProductSku sku) {
        ProductSku existSku = getSkuById(productId, skuId);
        
        if (sku.getSpecs() != null) {
            existSku.setSpecs(sku.getSpecs());
        }
        if (sku.getPrice() != null) {
            existSku.setPrice(sku.getPrice());
        }
        if (sku.getOriginalPrice() != null) {
            existSku.setOriginalPrice(sku.getOriginalPrice());
        }
        if (sku.getStock() != null) {
            existSku.setStock(sku.getStock());
        }
        if (sku.getImage() != null) {
            existSku.setImage(sku.getImage());
        }
        if (sku.getStatus() != null) {
            existSku.setStatus(sku.getStatus());
        }
        
        return productSkuRepository.save(existSku);
    }
    
    @Override
    @Transactional
    public void deleteSku(Long productId, Long skuId) {
        productSkuRepository.deleteById(skuId);
    }
    
    @Override
    public List<Product> getHotProducts(int limit) {
        List<Product> allHot = productRepository.findByOrderBySalesDesc();
        return allHot.subList(0, Math.min(limit, allHot.size()));
    }
    
    @Override
    public List<Product> getNewProducts(int limit) {
        List<Product> allNew = productRepository.findNewProducts();
        return allNew.subList(0, Math.min(limit, allNew.size()));
    }
}
