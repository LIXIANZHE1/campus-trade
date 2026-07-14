package com.library.dto;

import lombok.Data;

/**
 * 注册 & 登录共用 DTO
 */
@Data
public class AuthRequest {
    private String username;
    private String password;
    private String phone;  // 注册时用
}
