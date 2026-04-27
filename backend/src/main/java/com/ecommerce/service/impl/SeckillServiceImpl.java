package com.ecommerce.service.impl;

import com.ecommerce.entity.*;
import com.ecommerce.repository.*;
import com.ecommerce.service.SeckillService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class SeckillServiceImpl implements SeckillService {
    
    private final SeckillRepository seckillRepository;
    private final ProductRepository productRepository;
    private final ProductSkuRepository productSkuRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;
    
    private final Random random = new Random();
    
    @Override
    public List<Seckill> getActiveSeckills() {
        return seckillRepository.findActiveSeckills(LocalDateTime.now());
    }
    
    @Override
    public Seckill getSeckillById(Long id) {
        return seckillRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("秒杀活动不存在"));
    }
    
    @Override
    public Seckill getActiveSeckillById(Long id) {
        return seckillRepository.findActiveById(id, LocalDateTime.now())
                .orElseThrow(() -> new RuntimeException("秒杀活动不存在或已结束"));
    }
    
    @Override
    public Page<Seckill> getSeckillList(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        return seckillRepository.findAll(pageable);
    }
    
    @Override
    @Transactional
    public Seckill createSeckill(Seckill seckill) {
        Product product = productRepository.findById(seckill.getProductId())
                .orElseThrow(() -> new RuntimeException("商品不存在"));
        
        if (seckill.getSkuId() != null) {
            productSkuRepository.findById(seckill.getSkuId())
                    .orElseThrow(() -> new RuntimeException("SKU不存在"));
        }
        
        return seckillRepository.save(seckill);
    }
    
    @Override
    @Transactional
    public Seckill updateSeckill(Long id, Seckill seckill) {
        Seckill existSeckill = getSeckillById(id);
        
        if (seckill.getSeckillPrice() != null) {
            existSeckill.setSeckillPrice(seckill.getSeckillPrice());
        }
        if (seckill.getSeckillStock() != null) {
            existSeckill.setSeckillStock(seckill.getSeckillStock());
        }
        if (seckill.getSeckillLimit() != null) {
            existSeckill.setSeckillLimit(seckill.getSeckillLimit());
        }
        if (seckill.getSort() != null) {
            existSeckill.setSort(seckill.getSort());
        }
        if (seckill.getStatus() != null) {
            existSeckill.setStatus(seckill.getStatus());
        }
        if (seckill.getStartTime() != null) {
            existSeckill.setStartTime(seckill.getStartTime());
        }
        if (seckill.getEndTime() != null) {
            existSeckill.setEndTime(seckill.getEndTime());
        }
        
        return seckillRepository.save(existSeckill);
    }
    
    @Override
    @Transactional
    public void deleteSeckill(Long id) {
        seckillRepository.deleteById(id);
    }
    
    @Override
    @Transactional
    public Seckill updateStatus(Long id, Integer status) {
        Seckill seckill = getSeckillById(id);
        seckill.setStatus(status);
        return seckillRepository.save(seckill);
    }
    
    @Override
    @Transactional
    public String purchase(Long userId, Long seckillId, Integer quantity) {
        Seckill seckill = getActiveSeckillById(seckillId);
        
        if (seckill.getSeckillStock() < quantity) {
            throw new RuntimeException("库存不足");
        }
        
        if (quantity > seckill.getSeckillLimit()) {
            throw new RuntimeException("超出限购数量");
        }
        
        Product product = productRepository.findById(seckill.getProductId())
                .orElseThrow(() -> new RuntimeException("商品不存在"));
        
        BigDecimal price = seckill.getSeckillPrice();
        String specs = null;
        
        if (seckill.getSkuId() != null) {
            ProductSku sku = productSkuRepository.findById(seckill.getSkuId())
                    .orElseThrow(() -> new RuntimeException("SKU不存在"));
            specs = sku.getSpecs();
        }
        
        BigDecimal totalAmount = price.multiply(BigDecimal.valueOf(quantity));
        
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount);
        order.setFreightAmount(BigDecimal.ZERO);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setStatus(0);
        order.setPayType(1);
        order.setReceiverName("秒杀订单");
        order.setReceiverPhone("");
        order.setReceiverAddress("");
        order.setOrderType(1);
        
        Order savedOrder = orderRepository.save(order);
        
        OrderItem item = new OrderItem();
        item.setOrderId(savedOrder.getId());
        item.setOrderNo(savedOrder.getOrderNo());
        item.setProductId(seckill.getProductId());
        item.setSkuId(seckill.getSkuId());
        item.setProductName(product.getName());
        item.setProductImage(product.getImages());
        item.setSpecs(specs);
        item.setQuantity(quantity);
        item.setPrice(price);
        item.setTotalAmount(totalAmount);
        orderItemRepository.save(item);
        
        seckill.setSeckillStock(seckill.getSeckillStock() - quantity);
        seckillRepository.save(seckill);
        
        return savedOrder.getOrderNo();
    }
    
    private String generateOrderNo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");
        String timestamp = LocalDateTime.now().format(formatter);
        int randomNum = random.nextInt(9000) + 1000;
        return "SEC" + timestamp + randomNum;
    }
}
