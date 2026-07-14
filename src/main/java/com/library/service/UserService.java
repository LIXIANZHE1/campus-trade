package com.library.service;

import com.library.dto.AuthRequest;
import com.library.entity.User;

public interface UserService {
    User register(AuthRequest request);
    String login(AuthRequest request);
    User findById(Long id);
    User findByUsername(String username);
}
