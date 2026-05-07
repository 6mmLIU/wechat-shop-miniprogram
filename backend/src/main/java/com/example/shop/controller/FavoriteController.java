package com.example.shop.controller;

import com.example.shop.common.ApiResponse;
import com.example.shop.dto.FavoriteToggleRequest;
import com.example.shop.entity.Product;
import com.example.shop.service.CatalogService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/favorite")
public class FavoriteController {
  private final CatalogService catalogService;

  public FavoriteController(CatalogService catalogService) {
    this.catalogService = catalogService;
  }

  @PostMapping("/toggle")
  public ApiResponse<Map<String, Boolean>> toggle(@Valid @RequestBody FavoriteToggleRequest request) {
    return ApiResponse.ok(Map.of("favorite", catalogService.toggleFavorite(request.productId())));
  }

  @GetMapping("/list")
  public ApiResponse<List<Product>> list() {
    return ApiResponse.ok(catalogService.favorites());
  }

  @GetMapping("/check/{productId}")
  public ApiResponse<Map<String, Boolean>> check(@PathVariable Long productId) {
    return ApiResponse.ok(Map.of("favorite", catalogService.isFavorite(productId)));
  }
}
