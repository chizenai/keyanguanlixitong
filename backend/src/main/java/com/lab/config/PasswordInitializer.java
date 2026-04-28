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

        String[] usernames = {"admin", "manager", "researcher"};
        
        for (String username : usernames) {
            User user = userMapper.selectOne(
                    new LambdaQueryWrapper<User>().eq(User::getUsername, username)
            );
            
            if (user != null) {
                user.setPassword(encodedPassword);
                userMapper.updateById(user);
                System.out.println("Password reset for user: " + username);
            } else {
                System.out.println("User not found: " + username);
            }
        }

        System.out.println("================================");
        System.out.println("Password Initialization Complete!");
        System.out.println("All users now have password: 123456");
        System.out.println("================================");
    }
}