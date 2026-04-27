package com.ecommerce.config;

import com.ecommerce.entity.Category;
import com.ecommerce.entity.User;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) {
        initAdminUser();
        initCategories();
    }
    
    private void initAdminUser() {
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setEmail("admin@example.com");
            admin.setPhone("13800138000");
            admin.setRole("ADMIN");
            admin.setStatus(1);
            userRepository.save(admin);
            System.out.println("=== 管理员账号已创建: admin / 123456 ===");
        }
        
        if (!userRepository.existsByUsername("user")) {
            User user = new User();
            user.setUsername("user");
            user.setPassword(passwordEncoder.encode("123456"));
            user.setEmail("user@example.com");
            user.setPhone("13800138001");
            user.setRole("USER");
            user.setStatus(1);
            userRepository.save(user);
            System.out.println("=== 测试用户已创建: user / 123456 ===");
        }
    }
    
    private void initCategories() {
        if (categoryRepository.count() == 0) {
            String[][] categories = {
                {"Electronics", "0"},
                {"Clothing", "0"},
                {"Food", "0"},
                {"Home", "0"},
                {"Phone", "1"},
                {"Tablet", "1"},
                {"Laptop", "1"},
                {"Men", "2"},
                {"Women", "2"},
                {"Kids", "2"}
            };
            
            for (String[] cat : categories) {
                Category category = new Category();
                category.setName(cat[0]);
                category.setParentId(Long.parseLong(cat[1]));
                category.setSort((int) (Math.random() * 100));
                category.setStatus(1);
                categoryRepository.save(category);
            }
            System.out.println("=== 分类数据已初始化 ===");
        }
    }
}
