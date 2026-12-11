package com.bookworm.config;

import com.bookworm.entity.Role;

/** Principal placed in the SecurityContext after a JWT has been verified. */
public record AuthenticatedUser(Long id, String email, Role role) {
}
