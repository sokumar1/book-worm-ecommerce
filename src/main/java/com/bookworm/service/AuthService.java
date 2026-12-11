package com.bookworm.service;

import com.bookworm.dto.AuthResponse;
import com.bookworm.dto.LoginRequest;
import com.bookworm.dto.RegisterRequest;
import com.bookworm.dto.UserResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    UserResponse currentUser(Long userId);
}
