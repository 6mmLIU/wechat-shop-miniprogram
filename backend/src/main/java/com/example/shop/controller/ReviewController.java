package com.example.shop.controller;

import com.example.shop.common.ApiResponse;
import com.example.shop.dto.ReviewRequest;
import com.example.shop.entity.Review;
import com.example.shop.service.ReviewService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/review")
public class ReviewController {
  private final ReviewService reviewService;

  public ReviewController(ReviewService reviewService) {
    this.reviewService = reviewService;
  }

  @PostMapping
  public ApiResponse<Review> create(@Valid @RequestBody ReviewRequest request) {
    return ApiResponse.ok(reviewService.create(request));
  }

  @GetMapping("/product/{productId}")
  public ApiResponse<Map<String, Object>> productReviews(@PathVariable Long productId,
                                                         @RequestParam(defaultValue = "1") int page,
                                                         @RequestParam(defaultValue = "10") int pageSize) {
    return ApiResponse.ok(reviewService.productReviews(productId, page, pageSize));
  }
}
