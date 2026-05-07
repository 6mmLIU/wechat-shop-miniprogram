package com.example.shop.controller;

import com.example.shop.common.ApiResponse;
import com.example.shop.common.PageResult;
import com.example.shop.dto.OrderCreateRequest;
import com.example.shop.entity.OrderEntity;
import com.example.shop.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/order")
public class OrderController {
  private final OrderService orderService;

  public OrderController(OrderService orderService) {
    this.orderService = orderService;
  }

  @PostMapping("/create")
  public ApiResponse<OrderEntity> create(@Valid @RequestBody OrderCreateRequest request) {
    return ApiResponse.ok(orderService.create(request));
  }

  @GetMapping("/list")
  public ApiResponse<PageResult<OrderEntity>> list(@RequestParam(required = false) Integer status,
                                                   @RequestParam(defaultValue = "1") int page,
                                                   @RequestParam(defaultValue = "10") int pageSize) {
    return ApiResponse.ok(orderService.list(status, page, pageSize));
  }

  @GetMapping("/{id}")
  public ApiResponse<OrderEntity> detail(@PathVariable Long id) {
    return ApiResponse.ok(orderService.detailOwned(id));
  }

  @PostMapping("/{id}/pay")
  public ApiResponse<Void> pay(@PathVariable Long id) {
    orderService.pay(id);
    return ApiResponse.ok();
  }

  @PostMapping("/{id}/cancel")
  public ApiResponse<Void> cancel(@PathVariable Long id) {
    orderService.cancel(id);
    return ApiResponse.ok();
  }

  @PostMapping("/{id}/receive")
  public ApiResponse<Void> receive(@PathVariable Long id) {
    orderService.receive(id);
    return ApiResponse.ok();
  }
}
