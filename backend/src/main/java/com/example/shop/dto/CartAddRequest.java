package com.example.shop.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CartAddRequest(@NotNull Long productId, Long skuId, @Min(1) Integer quantity) {
}
