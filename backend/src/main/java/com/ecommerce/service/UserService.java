package com.ecommerce.service;

import com.ecommerce.dto.LoginDTO;
import com.ecommerce.dto.RegisterDTO;
import com.ecommerce.entity.User;

public interface UserService {
    User register(RegisterDTO registerDTO);
    String login(LoginDTO loginDTO);
    User getById(Long id);
    User getByUsername(String username);
    User updateUser(Long userId, User user);
}
