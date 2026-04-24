package com.example.API_demo.controller;

import com.example.API_demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        if (username == null || password == null || username.trim().isEmpty() || password.trim().isEmpty()) {
            return Map.of("success", false, "message", "用户名和密码不能为空");
        }

        boolean success = userService.register(username, password);
        if (success) {
            return Map.of("success", true, "message", "注册成功");
        } else {
            return Map.of("success", false, "message", "用户名已存在");
        }
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        if (username == null || password == null) {
            return Map.of("success", false, "message", "用户名和密码不能为空");
        }

        String token = userService.login(username, password);
        if (token != null) {
            return Map.of("success", true, "token", token, "username", username);
        } else {
            return Map.of("success", false, "message", "用户名或密码错误");
        }
    }
}
