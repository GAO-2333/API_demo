package com.example.API_demo.service;

import com.example.API_demo.entity.User;
import com.example.API_demo.mapper.UserMapper;
import com.example.API_demo.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    // 密码加密器
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 用户注册
     * @return 注册成功返回true，用户名已存在返回false
     */
    public boolean register(String username, String password) {
        // 检查用户名是否已存在
        User existingUser = userMapper.findByUsername(username);
        if (existingUser != null) {
            return false;
        }

        // 创建新用户
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));  // 加密密码
        user.setCreatedAt(LocalDateTime.now());

        userMapper.insert(user);
        return true;
    }

    /**
     * 用户登录
     * @return 登录成功返回JWT Token，失败返回null
     */
    public String login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            return null;
        }

        // 验证密码
        if (!passwordEncoder.matches(password, user.getPassword())) {
            return null;
        }

        // 生成Token
        return jwtUtil.generateToken(user.getId(), user.getUsername());
    }

    /**
     * 验证Token并获取用户ID
     */
    public Long getUserIdFromToken(String token) {
        if (!jwtUtil.validateToken(token)) {
            return null;
        }
        return jwtUtil.getUserIdFromToken(token);
    }
}
