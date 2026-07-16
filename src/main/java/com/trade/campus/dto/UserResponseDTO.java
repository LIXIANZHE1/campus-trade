package com.trade.campus.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 注册接口的响应体 —— 不暴露 password 字段
 */
@Data
@AllArgsConstructor
public class UserResponseDTO {
    private Long id;
    private String username;
    private String phone;
    private String role;
}
