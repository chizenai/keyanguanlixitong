package com.lab.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab.entity.User;
import com.lab.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class PasswordInitializer implements CommandLineRunner {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("================================");
        System.out.println("Password Initializer Running...");
        System.out.println("================================");

        String defaultPassword = "123456";
        String encodedPassword = passwordEncoder.encode(defaultPassword);
        
        System.out.println("Encoded password for '123456': " + encodedPassword);
        System.out.println("Password length: " + encodedPassword.length() + " (should be 60)");

        String[] usernames = {"admin", "manager", "researcher"};
        
        for (String username : usernames) {
            User user = userMapper.selectOne(
                    new LambdaQueryWrapper<User>().eq(User::getUsername, username)
            );
            
            if (user != null) {
                System.out.println("Found user: " + username + ", current password hash: " + user.getPassword());
                System.out.println("Current password length: " + user.getPassword().length());
                
                boolean matches = false;
                try {
                    matches = passwordEncoder.matches(defaultPassword, user.getPassword());
                    System.out.println("Password matches '123456': " + matches);
                } catch (Exception e) {
                    System.out.println("Error checking password: " + e.getMessage());
                    System.out.println("Password hash is INVALID, will reset...");
                    matches = false;
                }
                
                if (!matches) {
                    user.setPassword(encodedPassword);
                    userMapper.updateById(user);
                    System.out.println("Password RESET for user: " + username);
                } else {
                    System.out.println("Password is already correct for user: " + username);
                }
            } else {
                System.out.println("User NOT found: " + username);
            }
        }

        System.out.println("================================");
        System.out.println("Password Initialization Complete!");
        System.out.println("Default login credentials:");
        System.out.println("  - Username: admin");
        System.out.println("  - Password: 123456");
        System.out.println("================================");
    }
}