package com.library.demo;

import com.library.entity.enums.UserRole;

/** Hardcoded demo login (in-memory only — never written to MySQL). */
public record DemoAccount(
        String email,
        String password,
        String fullName,
        String displayRoleLabel,
        String userId,
        UserRole role,
        String blurb) {}
