package com.bookworm.service.support;

import com.bookworm.entity.User;
import com.bookworm.exception.BusinessException;
import com.bookworm.exception.ErrorCode;
import com.bookworm.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Resolves the authenticated user's entity; a valid token for a deleted account is treated as unauthenticated. */
@Component
@RequiredArgsConstructor
public class UserLoader {

    private final UserRepository userRepository;

    public User require(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED, "The account no longer exists."));
    }
}
