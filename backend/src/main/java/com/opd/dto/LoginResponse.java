package com.opd.dto;

/**
 * Response DTO returned after successful basic login.
 */
public record LoginResponse(
    String token,
    String username,
    String displayName,
    String role
) {
}
