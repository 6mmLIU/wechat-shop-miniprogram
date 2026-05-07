package com.example.shop.dto;

import jakarta.validation.constraints.NotBlank;

public record ShipRequest(@NotBlank String trackingNumber, String logisticsCompany) {
}
