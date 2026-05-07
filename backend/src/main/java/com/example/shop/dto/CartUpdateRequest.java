package com.example.shop.dto;

import jakarta.validation.constraints.NotNull;

public record CartUpdateRequest(@NotNull Long id, Integer quantity, Integer checked) {
}
