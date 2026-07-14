package com.library.controller;

import com.library.dto.AuthRequest;
import com.library.entity.User;
import com.library.interceptor.UserContext;
import com.library.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户控制器 —— 注册 / 登录 / 查看个人信息
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    /** 注册 */
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody AuthRequest request) {
        User user = userService.register(request);
        Map<String, Object> result = new HashMap<>();
        result.put("message", "注册成功");
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        return result;
    }

    /** 登录 */
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody AuthRequest request) {
        String token = userService.login(request);
        Map<String, Object> result = new HashMap<>();
        result.put("message", "登录成功");
        result.put("token", token);
        result.put("tokenType", "Bearer");
        return result;
    }

    /** 当前用户信息 */
    @GetMapping("/me")
    public Map<String, Object> me() {
        Long userId = UserContext.getCurrentUserId();
        User user = userService.findById(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("id", user.getId());
        result.put("username", user.getUsername());
        result.put("phone", user.getPhone());
        return result;
    }
}
