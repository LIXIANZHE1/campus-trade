package com.trade.campus.service;

import com.trade.campus.dto.AuthRequest;
import com.trade.campus.entity.User;

public interface UserService {
    User register(AuthRequest request);
    String login(AuthRequest request);
    User findById(Long id);
    User findByUsername(String username);
}
