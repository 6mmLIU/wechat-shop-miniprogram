package com.example.shop.dto;

public record LoginRequest(String code, String nickname, String avatarUrl, String phone) {
}
