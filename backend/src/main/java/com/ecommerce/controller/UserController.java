package com.ecommerce.controller;

import com.ecommerce.common.Result;
import com.ecommerce.entity.User;
import com.ecommerce.service.UserService;
import com.ecommerce.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    private final JwtUtil jwtUtil;
    
    @GetMapping("/info")
    public Result<User> getUserInfo(@RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtil.getUserId(token);
        User user = userService.getById(userId);
        user.setPassword(null);
        return Result.success(user);
    }
    
    @PutMapping("/update")
    public Result<User> updateUser(@RequestHeader("Authorization") String authorization, @RequestBody User user) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtil.getUserId(token);
        User updatedUser = userService.updateUser(userId, user);
        updatedUser.setPassword(null);
        return Result.success("更新成功", updatedUser);
    }
}
