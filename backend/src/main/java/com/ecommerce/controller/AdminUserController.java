package com.ecommerce.controller;

import com.ecommerce.common.Result;
import com.ecommerce.entity.User;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/user")
@RequiredArgsConstructor
public class AdminUserController {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    @GetMapping("/list")
    public Result<Page<User>> getUserList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        
        if (keyword != null && !keyword.isEmpty()) {
            return Result.success(userRepository.findAll((root, query, cb) -> {
                return cb.or(
                    cb.like(root.get("username"), "%" + keyword + "%"),
                    cb.like(root.get("email"), "%" + keyword + "%"),
                    cb.like(root.get("phone"), "%" + keyword + "%")
                );
            }, pageable));
        }
        
        return Result.success(userRepository.findAll(pageable));
    }
    
    @GetMapping("/{id}")
    public Result<User> getUserDetail(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        user.setPassword(null);
        return Result.success(user);
    }
    
    @PutMapping("/status")
    public Result<User> updateStatus(@RequestBody UpdateStatusRequest request) {
        User user = userRepository.findById(request.getId())
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        user.setStatus(request.getStatus());
        User savedUser = userRepository.save(user);
        savedUser.setPassword(null);
        return Result.success("状态更新成功", savedUser);
    }
    
    @PutMapping("/{id}")
    public Result<User> updateUser(@PathVariable Long id, @RequestBody User user) {
        User existUser = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        if (user.getEmail() != null) {
            existUser.setEmail(user.getEmail());
        }
        if (user.getPhone() != null) {
            existUser.setPhone(user.getPhone());
        }
        if (user.getAvatar() != null) {
            existUser.setAvatar(user.getAvatar());
        }
        if (user.getRole() != null) {
            existUser.setRole(user.getRole());
        }
        if (user.getStatus() != null) {
            existUser.setStatus(user.getStatus());
        }
        
        User savedUser = userRepository.save(existUser);
        savedUser.setPassword(null);
        return Result.success("更新成功", savedUser);
    }
    
    @lombok.Data
    public static class UpdateStatusRequest {
        private Long id;
        private Integer status;
    }
}
