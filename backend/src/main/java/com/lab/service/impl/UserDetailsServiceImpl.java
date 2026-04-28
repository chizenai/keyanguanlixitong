package com.lab.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab.entity.User;
import com.lab.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        System.out.println("Loading user by username: " + username);
        
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        
        if (user == null) {
            System.out.println("User not found: " + username);
            throw new UsernameNotFoundException("用户不存在: " + username);
        }
        
        System.out.println("User found: " + username + ", password hash: " + user.getPassword());
        
        if (user.getStatus() == 0) {
            throw new RuntimeException("用户已被禁用");
        }
        
        List<String> roles = null;
        List<String> permissions = null;
        
        try {
            roles = userMapper.selectRoleCodesByUserId(user.getId());
            System.out.println("Roles for user " + username + ": " + roles);
        } catch (Exception e) {
            System.out.println("Error getting roles: " + e.getMessage());
            roles = new ArrayList<>();
        }
        
        try {
            permissions = userMapper.selectPermissionCodesByUserId(user.getId());
            System.out.println("Permissions for user " + username + ": " + permissions);
        } catch (Exception e) {
            System.out.println("Error getting permissions: " + e.getMessage());
            permissions = new ArrayList<>();
        }
        
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        
        if (roles != null) {
            for (String role : roles) {
                authorities.add(new SimpleGrantedAuthority("ROLE_" + role));
            }
        }
        
        if (permissions != null) {
            for (String permission : permissions) {
                authorities.add(new SimpleGrantedAuthority(permission));
            }
        }
        
        System.out.println("Authorities for user " + username + ": " + authorities);
        
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                authorities
        );
    }
}