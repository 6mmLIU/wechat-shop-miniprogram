package com.example.shop.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record OrderCreateRequest(
    @NotEmpty List<@Valid OrderLineRequest> items,
    @NotNull Long addressId,
    Long userCouponId,
    String remark,
    Boolean fromCart
) {
}
