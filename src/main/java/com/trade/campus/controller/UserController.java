package com.trade.campus.controller;

import com.trade.campus.common.Result;
import com.trade.campus.dto.AuthRequest;
import com.trade.campus.dto.UserResponseDTO;
import com.trade.campus.entity.User;
import com.trade.campus.interceptor.UserContext;
import com.trade.campus.service.UserService;
import jakarta.validation.Valid;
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
    public Result<UserResponseDTO> register(@Valid @RequestBody AuthRequest request) {
        User user = userService.register(request);
        UserResponseDTO dto = new UserResponseDTO(user.getId(), user.getUsername(), user.getPhone(), user.getRole());
        return Result.success("注册成功", dto);
    }

    /** 登录 */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody AuthRequest request) {
        String token = userService.login(request);
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("tokenType", "Bearer");
        return Result.success("登录成功", data);
    }

    /** 当前用户信息 */
    @GetMapping("/me")
    public Result<UserResponseDTO> me() {
        Long userId = UserContext.getCurrentUserId();
        User user = userService.findById(userId);
        UserResponseDTO dto = new UserResponseDTO(user.getId(), user.getUsername(), user.getPhone(), user.getRole());
        return Result.success(dto);
    }
}
