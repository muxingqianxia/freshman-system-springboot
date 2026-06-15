package com.freshman.config;

import com.freshman.entity.User;
import com.freshman.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserService userService;

    @Override
    public void run(String... args) {
        if (userService.lambdaQuery().eq(User::getUsername, "admin").count() == 0) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(new BCryptPasswordEncoder().encode("admin123"));
            admin.setRealName("系统管理员");
            admin.setRole("admin");
            admin.setPhone("13800000000");
            admin.setEmail("admin@university.edu.cn");
            admin.setCreateTime(LocalDateTime.now());
            userService.save(admin);
            System.out.println("默认管理员账号已创建: admin / admin123");
        }
    }
}
