package com.example.shop.controller;

import com.example.shop.common.ApiResponse;
import com.example.shop.entity.Coupon;
import com.example.shop.entity.UserCoupon;
import com.example.shop.service.CouponService;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/coupon")
public class CouponController {
  private final CouponService couponService;

  public CouponController(CouponService couponService) {
    this.couponService = couponService;
  }

  @GetMapping("/available")
  public ApiResponse<List<Coupon>> available() {
    return ApiResponse.ok(couponService.available());
  }

  @PostMapping("/claim/{id}")
  public ApiResponse<UserCoupon> claim(@PathVariable Long id) {
    return ApiResponse.ok(couponService.claim(id));
  }

  @GetMapping("/mine")
  public ApiResponse<List<UserCoupon>> mine() {
    return ApiResponse.ok(couponService.mine());
  }

  @GetMapping("/usable")
  public ApiResponse<List<UserCoupon>> usable(@RequestParam BigDecimal amount) {
    return ApiResponse.ok(couponService.usable(amount));
  }
}
