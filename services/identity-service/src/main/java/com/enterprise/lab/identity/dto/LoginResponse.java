package com.enterprise.lab.identity.dto;

public record LoginResponse(String accessToken, String tokenType, long expiresIn) {
}