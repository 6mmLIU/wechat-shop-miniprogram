package com.example.shop.dto;

import jakarta.validation.constraints.NotBlank;

public record AddressRequest(
    @NotBlank String receiverName,
    @NotBlank String receiverPhone,
    String province,
    String city,
    String district,
    @NotBlank String detailAddress,
    Integer isDefault
) {
}
