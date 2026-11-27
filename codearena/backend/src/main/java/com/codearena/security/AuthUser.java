package com.codearena.security;

import com.codearena.domain.Role;

public record AuthUser(Long id, String email, Role role) {
    public boolean isAdmin() { return role == Role.ADMIN; }
}
