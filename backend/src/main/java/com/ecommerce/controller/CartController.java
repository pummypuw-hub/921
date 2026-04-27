package com.ecommerce.controller;

import com.ecommerce.common.Result;
import com.ecommerce.entity.Cart;
import com.ecommerce.service.CartService;
import com.ecommerce.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {
    
    private final CartService cartService;
    private final JwtUtil jwtUtil;
    
    @GetMapping("/list")
    public Result<List<Cart>> getCartList(@RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtil.getUserId(token);
        List<Cart> carts = cartService.getCartList(userId);
        return Result.success(carts);
    }
    
    @PostMapping("/add")
    public Result<Cart> addToCart(
            @RequestHeader("Authorization") String authorization,
            @RequestBody AddCartRequest request) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtil.getUserId(token);
        Cart cart = cartService.addToCart(userId, request.getProductId(), request.getSkuId(), request.getQuantity());
        return Result.success("添加成功", cart);
    }
    
    @PutMapping("/update")
    public Result<Cart> updateCart(
            @RequestHeader("Authorization") String authorization,
            @RequestBody UpdateCartRequest request) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtil.getUserId(token);
        Cart cart = cartService.updateCart(userId, request.getCartId(), request.getQuantity());
        return Result.success("更新成功", cart);
    }
    
    @DeleteMapping("/delete")
    public Result<Void> deleteCart(
            @RequestHeader("Authorization") String authorization,
            @RequestBody List<Long> cartIds) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtil.getUserId(token);
        cartService.deleteCart(userId, cartIds);
        return Result.success();
    }
    
    @PutMapping("/checked")
    public Result<Cart> updateChecked(
            @RequestHeader("Authorization") String authorization,
            @RequestBody UpdateCheckedRequest request) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtil.getUserId(token);
        Cart cart = cartService.updateChecked(userId, request.getCartId(), request.getChecked());
        return Result.success("更新成功", cart);
    }
    
    @GetMapping("/count")
    public Result<Integer> getCartCount(@RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtil.getUserId(token);
        int count = cartService.getCartCount(userId);
        return Result.success(count);
    }
    
    @lombok.Data
    public static class AddCartRequest {
        private Long productId;
        private Long skuId;
        private Integer quantity;
    }
    
    @lombok.Data
    public static class UpdateCartRequest {
        private Long cartId;
        private Integer quantity;
    }
    
    @lombok.Data
    public static class UpdateCheckedRequest {
        private Long cartId;
        private Integer checked;
    }
}
