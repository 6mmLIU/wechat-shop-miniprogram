package com.example.shop.dto;

import java.math.BigDecimal;

public record ProductSaveRequest(
    Long categoryId,
    String name,
    BigDecimal price,
    BigDecimal originalPrice,
    Integer stock,
    String mainImage,
    String description,
    Integer status,
    Integer isRecommend
) {
}
