package com.bookworm.service.impl;

import com.bookworm.config.JwtService;
import com.bookworm.dto.AuthResponse;
import com.bookworm.dto.LoginRequest;
import com.bookworm.dto.RegisterRequest;
import com.bookworm.dto.UserResponse;
import com.bookworm.entity.Role;
import com.bookworm.entity.User;
import com.bookworm.exception.BusinessException;
import com.bookworm.exception.ErrorCode;
import com.bookworm.mapper.UserMapper;
import com.bookworm.repository.UserRepository;
import com.bookworm.service.AuthService;
import com.bookworm.service.support.UserLoader;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {

    private static final String BEARER = "Bearer";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final UserLoader userLoader;

    @Override
    public AuthResponse register(RegisterRequest request) {
        String email = normalize(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new BusinessException(ErrorCode.EMAIL_ALREADY_REGISTERED, "This email address is already registered.");
        }
        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(Role.USER);
        user = userRepository.saveAndFlush(user);
        return authResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(normalize(request.email()))
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_CREDENTIALS, "Invalid email or password."));
        return authResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse currentUser(Long userId) {
        return userMapper.toResponse(userLoader.require(userId));
    }

    private AuthResponse authResponse(User user) {
        return new AuthResponse(jwtService.generateToken(user), BEARER, jwtService.expiresInSeconds(),
                userMapper.toResponse(user));
    }

    private static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
