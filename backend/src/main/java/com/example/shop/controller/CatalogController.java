package com.example.shop.controller;

import com.example.shop.common.ApiResponse;
import com.example.shop.common.PageResult;
import com.example.shop.entity.Banner;
import com.example.shop.entity.Category;
import com.example.shop.entity.Product;
import com.example.shop.service.CatalogService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CatalogController {
  private final CatalogService catalogService;

  public CatalogController(CatalogService catalogService) {
    this.catalogService = catalogService;
  }

  @GetMapping("/api/product/list")
  public ApiResponse<PageResult<Product>> products(
      @RequestParam(required = false) Long categoryId,
      @RequestParam(required = false) String keyword,
      @RequestParam(required = false) String sort,
      @RequestParam(required = false) Integer recommend,
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "10") int pageSize
  ) {
    return ApiResponse.ok(catalogService.listProducts(categoryId, keyword, sort, recommend, false, page, pageSize));
  }

  @GetMapping("/api/product/{id}")
  public ApiResponse<Product> detail(@PathVariable Long id) {
    return ApiResponse.ok(catalogService.detail(id, true));
  }

  @GetMapping("/api/category/list")
  public ApiResponse<List<Category>> categories() {
    return ApiResponse.ok(catalogService.categories());
  }

  @GetMapping("/api/banner/list")
  public ApiResponse<List<Banner>> banners() {
    return ApiResponse.ok(catalogService.banners());
  }
}
