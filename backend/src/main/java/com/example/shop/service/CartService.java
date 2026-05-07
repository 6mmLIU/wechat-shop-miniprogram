package com.example.shop.service;

import com.example.shop.common.BusinessException;
import com.example.shop.dto.CartAddRequest;
import com.example.shop.dto.CartUpdateRequest;
import com.example.shop.entity.CartView;
import com.example.shop.entity.Product;
import com.example.shop.entity.ProductSku;
import com.example.shop.mapper.CartMapper;
import com.example.shop.mapper.ProductMapper;
import com.example.shop.mapper.ProductSkuMapper;
import com.example.shop.security.AuthContext;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CartService {
  private final CartMapper cartMapper;
  private final ProductMapper productMapper;
  private final ProductSkuMapper skuMapper;

  public CartService(CartMapper cartMapper, ProductMapper productMapper, ProductSkuMapper skuMapper) {
    this.cartMapper = cartMapper;
    this.productMapper = productMapper;
    this.skuMapper = skuMapper;
  }

  public void add(CartAddRequest request) {
    Long skuId = normalizeSku(request.skuId());
    Integer quantity = request.quantity() == null ? 1 : request.quantity();
    Product product = productMapper.findById(request.productId());
    if (product == null || product.getStatus() == 0) {
      throw new BusinessException("商品不存在或已下架");
    }
    int available = product.getStock();
    if (skuId > 0) {
      ProductSku sku = skuMapper.findById(skuId);
      if (sku == null || !sku.getProductId().equals(product.getId())) {
        throw new BusinessException("规格不存在");
      }
      available = Math.min(available, sku.getStock());
    }
    if (quantity > available) {
      throw new BusinessException("库存不足");
    }
    Long userId = AuthContext.userId();
    Long existing = cartMapper.findExisting(userId, request.productId(), skuId);
    if (existing == null) {
      CartView cart = new CartView();
      cart.setUserId(userId);
      cart.setProductId(request.productId());
      cart.setSkuId(skuId);
      cart.setQuantity(quantity);
      cartMapper.insert(cart);
    } else {
      cartMapper.increase(existing, quantity);
    }
  }

  public List<CartView> list() {
    return cartMapper.list(AuthContext.userId());
  }

  public void update(CartUpdateRequest request) {
    if (request.quantity() != null && request.quantity() < 1) {
      throw new BusinessException("数量不能小于 1");
    }
    if (cartMapper.update(request.id(), AuthContext.userId(), request.quantity(), request.checked()) == 0) {
      throw new BusinessException(404, "购物车记录不存在");
    }
  }

  public void delete(Long id) {
    if (cartMapper.delete(id, AuthContext.userId()) == 0) {
      throw new BusinessException(404, "购物车记录不存在");
    }
  }

  private Long normalizeSku(Long skuId) {
    return skuId == null ? 0L : skuId;
  }
}
