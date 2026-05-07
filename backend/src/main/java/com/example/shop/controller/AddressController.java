package com.example.shop.controller;

import com.example.shop.common.ApiResponse;
import com.example.shop.dto.AddressRequest;
import com.example.shop.entity.Address;
import com.example.shop.service.AddressService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/address")
public class AddressController {
  private final AddressService addressService;

  public AddressController(AddressService addressService) {
    this.addressService = addressService;
  }

  @GetMapping("/list")
  public ApiResponse<List<Address>> list() {
    return ApiResponse.ok(addressService.list());
  }

  @PostMapping
  public ApiResponse<Address> create(@Valid @RequestBody AddressRequest request) {
    return ApiResponse.ok(addressService.create(request));
  }

  @PutMapping("/{id}")
  public ApiResponse<Address> update(@PathVariable Long id, @Valid @RequestBody AddressRequest request) {
    return ApiResponse.ok(addressService.update(id, request));
  }

  @DeleteMapping("/{id}")
  public ApiResponse<Void> delete(@PathVariable Long id) {
    addressService.delete(id);
    return ApiResponse.ok();
  }

  @PutMapping("/{id}/default")
  public ApiResponse<Void> setDefault(@PathVariable Long id) {
    addressService.setDefault(id);
    return ApiResponse.ok();
  }
}
