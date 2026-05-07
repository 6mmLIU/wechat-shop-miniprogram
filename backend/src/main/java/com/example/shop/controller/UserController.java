package com.example.shop.controller;

import com.example.shop.common.ApiResponse;
import com.example.shop.dto.LoginRequest;
import com.example.shop.dto.ProfileRequest;
import com.example.shop.entity.User;
import com.example.shop.service.UserService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
public class UserController {
  private final UserService userService;

  public UserController(UserService userService) {
    this.userService = userService;
  }

  @PostMapping("/login")
  public ApiResponse<Map<String, Object>> login(@RequestBody LoginRequest request) {
    return ApiResponse.ok(userService.login(request));
  }

  @GetMapping("/profile")
  public ApiResponse<User> profile() {
    return ApiResponse.ok(userService.profile());
  }

  @PutMapping("/profile")
  public ApiResponse<User> update(@Valid @RequestBody ProfileRequest request) {
    return ApiResponse.ok(userService.update(request));
  }
}
