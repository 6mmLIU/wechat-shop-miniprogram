package com.example.shop.controller;

import com.example.shop.common.ApiResponse;
import com.example.shop.dto.CartAddRequest;
import com.example.shop.dto.CartUpdateRequest;
import com.example.shop.entity.CartView;
import com.example.shop.service.CartService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart")
public class CartController {
  private final CartService cartService;

  public CartController(CartService cartService) {
    this.cartService = cartService;
  }

  @PostMapping("/add")
  public ApiResponse<Void> add(@Valid @RequestBody CartAddRequest request) {
    cartService.add(request);
    return ApiResponse.ok();
  }

  @GetMapping("/list")
  public ApiResponse<List<CartView>> list() {
    return ApiResponse.ok(cartService.list());
  }

  @PutMapping("/update")
  public ApiResponse<Void> update(@Valid @RequestBody CartUpdateRequest request) {
    cartService.update(request);
    return ApiResponse.ok();
  }

  @DeleteMapping("/delete")
  public ApiResponse<Void> delete(@RequestParam Long id) {
    cartService.delete(id);
    return ApiResponse.ok();
  }
}
