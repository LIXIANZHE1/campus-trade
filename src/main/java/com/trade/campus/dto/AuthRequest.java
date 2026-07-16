package com.trade.campus.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 注册 & 登录共用 DTO
 */
@Data
public class AuthRequest {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    private String phone;  // 注册时用
}
