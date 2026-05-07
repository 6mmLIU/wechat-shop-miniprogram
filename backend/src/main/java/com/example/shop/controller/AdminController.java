package com.example.shop.controller;

import com.example.shop.common.ApiResponse;
import com.example.shop.common.PageResult;
import com.example.shop.dto.BannerSaveRequest;
import com.example.shop.dto.CouponSaveRequest;
import com.example.shop.dto.ProductSaveRequest;
import com.example.shop.dto.ShipRequest;
import com.example.shop.entity.Banner;
import com.example.shop.entity.Category;
import com.example.shop.entity.Coupon;
import com.example.shop.entity.OrderEntity;
import com.example.shop.entity.Product;
import com.example.shop.entity.Review;
import com.example.shop.entity.User;
import com.example.shop.mapper.CategoryMapper;
import com.example.shop.security.AuthContext;
import com.example.shop.service.AdminContentService;
import com.example.shop.service.CatalogService;
import com.example.shop.service.CouponService;
import com.example.shop.service.OrderService;
import com.example.shop.service.ReviewService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
  private final CatalogService catalogService;
  private final OrderService orderService;
  private final CouponService couponService;
  private final ReviewService reviewService;
  private final AdminContentService contentService;
  private final CategoryMapper categoryMapper;

  public AdminController(CatalogService catalogService, OrderService orderService, CouponService couponService,
                         ReviewService reviewService, AdminContentService contentService, CategoryMapper categoryMapper) {
    this.catalogService = catalogService;
    this.orderService = orderService;
    this.couponService = couponService;
    this.reviewService = reviewService;
    this.contentService = contentService;
    this.categoryMapper = categoryMapper;
  }

  @GetMapping("/dashboard")
  public ApiResponse<Map<String, Object>> dashboard() {
    AuthContext.requireAdmin();
    return ApiResponse.ok(orderService.dashboard());
  }

  @GetMapping("/product/list")
  public ApiResponse<PageResult<Product>> products(@RequestParam(required = false) Long categoryId,
                                                   @RequestParam(required = false) String keyword,
                                                   @RequestParam(required = false) String sort,
                                                   @RequestParam(defaultValue = "1") int page,
                                                   @RequestParam(defaultValue = "10") int pageSize) {
    AuthContext.requireAdmin();
    return ApiResponse.ok(catalogService.listProducts(categoryId, keyword, sort, null, true, page, pageSize));
  }

  @PostMapping("/product")
  public ApiResponse<Product> createProduct(@Valid @RequestBody ProductSaveRequest request) {
    AuthContext.requireAdmin();
    return ApiResponse.ok(catalogService.createProduct(request));
  }

  @PutMapping("/product/{id}")
  public ApiResponse<Product> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductSaveRequest request) {
    AuthContext.requireAdmin();
    return ApiResponse.ok(catalogService.updateProduct(id, request));
  }

  @PutMapping("/product/{id}/status")
  public ApiResponse<Void> productStatus(@PathVariable Long id, @RequestParam Integer status) {
    AuthContext.requireAdmin();
    catalogService.updateStatus(id, status);
    return ApiResponse.ok();
  }

  @GetMapping("/category/list")
  public ApiResponse<List<Category>> categories() {
    AuthContext.requireAdmin();
    return ApiResponse.ok(categoryMapper.listAll());
  }

  @PostMapping("/category")
  public ApiResponse<Category> createCategory(@RequestBody Category category) {
    AuthContext.requireAdmin();
    categoryMapper.insert(category);
    return ApiResponse.ok(category);
  }

  @PutMapping("/category/{id}")
  public ApiResponse<Void> updateCategory(@PathVariable Long id, @RequestBody Category category) {
    AuthContext.requireAdmin();
    category.setId(id);
    categoryMapper.update(category);
    return ApiResponse.ok();
  }

  @DeleteMapping("/category/{id}")
  public ApiResponse<Void> deleteCategory(@PathVariable Long id) {
    AuthContext.requireAdmin();
    categoryMapper.delete(id);
    return ApiResponse.ok();
  }

  @GetMapping("/order/list")
  public ApiResponse<PageResult<OrderEntity>> orders(@RequestParam(required = false) Integer status,
                                                     @RequestParam(required = false) String keyword,
                                                     @RequestParam(defaultValue = "1") int page,
                                                     @RequestParam(defaultValue = "10") int pageSize) {
    AuthContext.requireAdmin();
    return ApiResponse.ok(orderService.listAdmin(status, keyword, page, pageSize));
  }

  @GetMapping("/order/{id}")
  public ApiResponse<OrderEntity> orderDetail(@PathVariable Long id) {
    AuthContext.requireAdmin();
    return ApiResponse.ok(orderService.detailAdmin(id));
  }

  @PostMapping("/order/{id}/ship")
  public ApiResponse<Void> ship(@PathVariable Long id, @Valid @RequestBody ShipRequest request) {
    AuthContext.requireAdmin();
    orderService.ship(id, request);
    return ApiResponse.ok();
  }

  @GetMapping("/user/list")
  public ApiResponse<PageResult<User>> users(@RequestParam(required = false) String keyword,
                                             @RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "10") int pageSize) {
    AuthContext.requireAdmin();
    return ApiResponse.ok(contentService.listUsers(keyword, page, pageSize));
  }

  @PutMapping("/user/{id}/status")
  public ApiResponse<Void> userStatus(@PathVariable Long id, @RequestParam Integer status) {
    AuthContext.requireAdmin();
    contentService.setUserStatus(id, status);
    return ApiResponse.ok();
  }

  @GetMapping("/coupon/list")
  public ApiResponse<PageResult<Coupon>> coupons(@RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "10") int pageSize) {
    AuthContext.requireAdmin();
    return ApiResponse.ok(couponService.listAdmin(page, pageSize));
  }

  @PostMapping("/coupon")
  public ApiResponse<Coupon> createCoupon(@Valid @RequestBody CouponSaveRequest request) {
    AuthContext.requireAdmin();
    return ApiResponse.ok(couponService.create(request));
  }

  @PutMapping("/coupon/{id}")
  public ApiResponse<Coupon> updateCoupon(@PathVariable Long id, @Valid @RequestBody CouponSaveRequest request) {
    AuthContext.requireAdmin();
    return ApiResponse.ok(couponService.update(id, request));
  }

  @GetMapping("/review/list")
  public ApiResponse<PageResult<Review>> reviews(@RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "10") int pageSize) {
    AuthContext.requireAdmin();
    return ApiResponse.ok(reviewService.listAdmin(page, pageSize));
  }

  @DeleteMapping("/review/{id}")
  public ApiResponse<Void> deleteReview(@PathVariable Long id) {
    AuthContext.requireAdmin();
    reviewService.delete(id);
    return ApiResponse.ok();
  }

  @GetMapping("/banner/list")
  public ApiResponse<PageResult<Banner>> banners(@RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "10") int pageSize) {
    AuthContext.requireAdmin();
    return ApiResponse.ok(contentService.listBanners(page, pageSize));
  }

  @PostMapping("/banner")
  public ApiResponse<Banner> createBanner(@Valid @RequestBody BannerSaveRequest request) {
    AuthContext.requireAdmin();
    return ApiResponse.ok(contentService.createBanner(request));
  }

  @PutMapping("/banner/{id}")
  public ApiResponse<Banner> updateBanner(@PathVariable Long id, @Valid @RequestBody BannerSaveRequest request) {
    AuthContext.requireAdmin();
    return ApiResponse.ok(contentService.updateBanner(id, request));
  }

  @DeleteMapping("/banner/{id}")
  public ApiResponse<Void> deleteBanner(@PathVariable Long id) {
    AuthContext.requireAdmin();
    contentService.deleteBanner(id);
    return ApiResponse.ok();
  }
}
