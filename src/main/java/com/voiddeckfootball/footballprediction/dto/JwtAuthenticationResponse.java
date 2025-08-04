package com.voiddeckfootball.footballprediction.dto;

public record JwtAuthenticationResponse(
    String accessToken,
    String tokenType,
    Long expiresIn,
    String username,
    String email,
    String role
) {
    public JwtAuthenticationResponse(String accessToken, Long expiresIn, String username, String email, String role) {
        this(accessToken, "Bearer", expiresIn, username, email, role);
    }
}