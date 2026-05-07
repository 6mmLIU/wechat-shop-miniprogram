package com.example.shop.service;

import com.example.shop.common.BusinessException;
import com.example.shop.dto.AddressRequest;
import com.example.shop.entity.Address;
import com.example.shop.mapper.AddressMapper;
import com.example.shop.security.AuthContext;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AddressService {
  private final AddressMapper addressMapper;

  public AddressService(AddressMapper addressMapper) {
    this.addressMapper = addressMapper;
  }

  public List<Address> list() {
    return addressMapper.list(AuthContext.userId());
  }

  @Transactional
  public Address create(AddressRequest request) {
    Long userId = AuthContext.userId();
    if (isDefault(request.isDefault())) {
      addressMapper.clearDefault(userId);
    }
    Address address = toAddress(null, userId, request);
    addressMapper.insert(address);
    return address;
  }

  @Transactional
  public Address update(Long id, AddressRequest request) {
    Long userId = AuthContext.userId();
    if (isDefault(request.isDefault())) {
      addressMapper.clearDefault(userId);
    }
    Address address = toAddress(id, userId, request);
    if (addressMapper.update(address) == 0) {
      throw new BusinessException(404, "地址不存在");
    }
    return addressMapper.findOwned(id, userId);
  }

  public void delete(Long id) {
    if (addressMapper.delete(id, AuthContext.userId()) == 0) {
      throw new BusinessException(404, "地址不存在");
    }
  }

  @Transactional
  public void setDefault(Long id) {
    Long userId = AuthContext.userId();
    addressMapper.clearDefault(userId);
    if (addressMapper.setDefault(id, userId) == 0) {
      throw new BusinessException(404, "地址不存在");
    }
  }

  private Address toAddress(Long id, Long userId, AddressRequest request) {
    Address address = new Address();
    address.setId(id);
    address.setUserId(userId);
    address.setReceiverName(request.receiverName());
    address.setReceiverPhone(request.receiverPhone());
    address.setProvince(request.province());
    address.setCity(request.city());
    address.setDistrict(request.district());
    address.setDetailAddress(request.detailAddress());
    address.setIsDefault(isDefault(request.isDefault()) ? 1 : 0);
    return address;
  }

  private boolean isDefault(Integer value) {
    return value != null && value == 1;
  }
}
