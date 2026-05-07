package com.example.shop.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ReviewRequest(@NotNull Long orderItemId, @Min(1) @Max(5) Integer rating, String content, String images) {
}
