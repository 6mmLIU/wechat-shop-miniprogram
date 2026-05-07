package com.example.shop.dto;

public record BannerSaveRequest(
    String title,
    String imageUrl,
    String linkType,
    Long linkId,
    Integer sortOrder,
    Integer status
) {
}
