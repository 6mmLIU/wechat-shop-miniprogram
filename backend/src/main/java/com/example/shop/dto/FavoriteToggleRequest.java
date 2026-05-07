package com.example.shop.dto;

import jakarta.validation.constraints.NotNull;

public record FavoriteToggleRequest(@NotNull Long productId) {
}
