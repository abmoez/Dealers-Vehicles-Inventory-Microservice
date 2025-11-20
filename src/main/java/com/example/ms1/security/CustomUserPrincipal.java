package com.example.ms1.security;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class CustomUserPrincipal {
    private final String userId;
    private final String tenantId;
    private final List<String> roles;

    public boolean isAdmin() {
        return roles.contains("GLOBAL_ADMIN");
    }
}