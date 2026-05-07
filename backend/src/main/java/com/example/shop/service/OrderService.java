package com.example.shop.service;

import com.example.shop.common.BusinessException;
import com.example.shop.common.PageResult;
import com.example.shop.dto.OrderCreateRequest;
import com.example.shop.dto.OrderLineRequest;
import com.example.shop.dto.ShipRequest;
import com.example.shop.entity.Address;
import com.example.shop.entity.OrderEntity;
import com.example.shop.entity.OrderItem;
import com.example.shop.entity.Product;
import com.example.shop.entity.ProductSku;
import com.example.shop.entity.UserCoupon;
import com.example.shop.mapper.AddressMapper;
import com.example.shop.mapper.CartMapper;
import com.example.shop.mapper.CouponMapper;
import com.example.shop.mapper.OrderItemMapper;
import com.example.shop.mapper.OrderMapper;
import com.example.shop.mapper.ProductMapper;
import com.example.shop.mapper.ProductSkuMapper;
import com.example.shop.mapper.UserCouponMapper;
import com.example.shop.security.AuthContext;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
  private static final BigDecimal FREE_FREIGHT_LINE = new BigDecimal("99.00");
  private static final BigDecimal DEFAULT_FREIGHT = new BigDecimal("10.00");

  private final OrderMapper orderMapper;
  private final OrderItemMapper orderItemMapper;
  private final ProductMapper productMapper;
  private final ProductSkuMapper skuMapper;
  private final AddressMapper addressMapper;
  private final CartMapper cartMapper;
  private final UserCouponMapper userCouponMapper;
  private final CouponMapper couponMapper;

  public OrderService(OrderMapper orderMapper, OrderItemMapper orderItemMapper, ProductMapper productMapper,
                      ProductSkuMapper skuMapper, AddressMapper addressMapper, CartMapper cartMapper,
                      UserCouponMapper userCouponMapper, CouponMapper couponMapper) {
    this.orderMapper = orderMapper;
    this.orderItemMapper = orderItemMapper;
    this.productMapper = productMapper;
    this.skuMapper = skuMapper;
    this.addressMapper = addressMapper;
    this.cartMapper = cartMapper;
    this.userCouponMapper = userCouponMapper;
    this.couponMapper = couponMapper;
  }

  @Transactional
  public OrderEntity create(OrderCreateRequest request) {
    Long userId = AuthContext.userId();
    Address address = addressMapper.findOwned(request.addressId(), userId);
    if (address == null) {
      throw new BusinessException("收货地址不存在");
    }

    List<OrderItem> items = new ArrayList<>();
    BigDecimal total = BigDecimal.ZERO;
    for (OrderLineRequest line : request.items()) {
      OrderItem item = buildAndLockItem(line);
      items.add(item);
      total = total.add(item.getSubtotal());
    }

    BigDecimal freight = total.compareTo(FREE_FREIGHT_LINE) >= 0 ? BigDecimal.ZERO : DEFAULT_FREIGHT;
    BigDecimal discount = BigDecimal.ZERO;
    Long couponId = null;
    if (request.userCouponId() != null) {
      UserCoupon userCoupon = userCouponMapper.findOwnedForUpdate(request.userCouponId(), userId);
      if (userCoupon == null || userCoupon.getStatus() != 0) {
        throw new BusinessException("优惠券不可用");
      }
      if (userCoupon.getEndTime().isBefore(LocalDateTime.now()) || userCoupon.getMinAmount().compareTo(total) > 0) {
        throw new BusinessException("优惠券不满足使用条件");
      }
      couponId = userCoupon.getCouponId();
      discount = calculateDiscount(userCoupon, total);
    }

    OrderEntity order = new OrderEntity();
    order.setOrderNo(generateOrderNo());
    order.setUserId(userId);
    order.setTotalAmount(total);
    order.setDiscountAmount(discount);
    order.setFreightAmount(freight);
    order.setPayAmount(total.add(freight).subtract(discount).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP));
    order.setStatus(0);
    order.setReceiverName(address.getReceiverName());
    order.setReceiverPhone(address.getReceiverPhone());
    order.setReceiverAddress(address.fullAddress());
    order.setCouponId(couponId);
    order.setUserCouponId(request.userCouponId());
    order.setRemark(request.remark());
    orderMapper.insert(order);

    for (OrderItem item : items) {
      item.setOrderId(order.getId());
      orderItemMapper.insert(item);
      if (Boolean.TRUE.equals(request.fromCart()) && item.getId() != null) {
        // no-op; cart records are deleted from request cartId below.
      }
    }
    if (request.userCouponId() != null) {
      userCouponMapper.markUsed(request.userCouponId(), order.getId());
    }
    if (Boolean.TRUE.equals(request.fromCart())) {
      for (OrderLineRequest line : request.items()) {
        if (line.cartId() != null) {
          cartMapper.delete(line.cartId(), userId);
        }
      }
    }
    return detailOwned(order.getId());
  }

  public PageResult<OrderEntity> list(Integer status, int page, int pageSize) {
    Long userId = AuthContext.userId();
    int safePage = Math.max(page, 1);
    int safeSize = Math.min(Math.max(pageSize, 1), 50);
    List<OrderEntity> orders = orderMapper.listByUser(userId, status, (safePage - 1) * safeSize, safeSize);
    attachItems(orders);
    return new PageResult<>(orderMapper.countByUser(userId, status), safePage, safeSize, orders);
  }

  public OrderEntity detailOwned(Long id) {
    OrderEntity order = orderMapper.findOwned(id, AuthContext.userId());
    if (order == null) {
      throw new BusinessException(404, "订单不存在");
    }
    order.setItems(orderItemMapper.listByOrder(order.getId()));
    return order;
  }

  public OrderEntity detailAdmin(Long id) {
    OrderEntity order = orderMapper.findById(id);
    if (order == null) {
      throw new BusinessException(404, "订单不存在");
    }
    order.setItems(orderItemMapper.listByOrder(order.getId()));
    return order;
  }

  @Transactional
  public void pay(Long id) {
    Long userId = AuthContext.userId();
    if (orderMapper.markPaid(id, userId) == 0) {
      throw new BusinessException("订单状态不可支付");
    }
    for (OrderItem item : orderItemMapper.listByOrder(id)) {
      productMapper.increaseSales(item.getProductId(), item.getQuantity());
    }
  }

  @Transactional
  public void cancel(Long id) {
    Long userId = AuthContext.userId();
    OrderEntity order = orderMapper.findOwned(id, userId);
    if (order == null || order.getStatus() != 0) {
      throw new BusinessException("订单状态不可取消");
    }
    if (orderMapper.cancelOwned(id, userId) == 0) {
      throw new BusinessException("订单状态不可取消");
    }
    for (OrderItem item : orderItemMapper.listByOrder(id)) {
      productMapper.restoreStock(item.getProductId(), item.getQuantity());
      if (item.getSkuId() != null && item.getSkuId() > 0) {
        skuMapper.restoreStock(item.getSkuId(), item.getQuantity());
      }
    }
    if (order.getUserCouponId() != null) {
      userCouponMapper.release(order.getUserCouponId());
      couponMapper.increaseRemain(order.getCouponId());
    }
  }

  public void receive(Long id) {
    if (orderMapper.receive(id, AuthContext.userId()) == 0) {
      throw new BusinessException("订单状态不可确认收货");
    }
  }

  public PageResult<OrderEntity> listAdmin(Integer status, String keyword, int page, int pageSize) {
    int safePage = Math.max(page, 1);
    int safeSize = Math.min(Math.max(pageSize, 1), 50);
    List<OrderEntity> orders = orderMapper.listAdmin(status, keyword, (safePage - 1) * safeSize, safeSize);
    attachItems(orders);
    return new PageResult<>(orderMapper.countAdmin(status, keyword), safePage, safeSize, orders);
  }

  public void ship(Long id, ShipRequest request) {
    String trace = "已揽收|" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + ";运输中|等待物流节点更新";
    if (orderMapper.ship(id, request.trackingNumber(), request.logisticsCompany(), trace) == 0) {
      throw new BusinessException("订单状态不可发货");
    }
  }

  public Map<String, Object> dashboard() {
    return Map.of(
        "todayOrders", orderMapper.todayOrders(),
        "todaySales", orderMapper.todaySales(),
        "pendingShip", orderMapper.pendingShip(),
        "salesTrend", orderMapper.salesTrend()
    );
  }

  private OrderItem buildAndLockItem(OrderLineRequest line) {
    Product product = productMapper.findById(line.productId());
    if (product == null || product.getStatus() == 0) {
      throw new BusinessException("商品不存在或已下架");
    }
    Integer quantity = line.quantity();
    Long skuId = line.skuId() == null ? 0L : line.skuId();
    BigDecimal price = product.getPrice();
    String specName = null;
    String specValue = null;
    String image = product.getMainImage();
    if (skuId > 0) {
      ProductSku sku = skuMapper.findById(skuId);
      if (sku == null || !sku.getProductId().equals(product.getId())) {
        throw new BusinessException("商品规格不存在");
      }
      price = sku.getPrice() == null ? product.getPrice() : sku.getPrice();
      specName = sku.getSpecName();
      specValue = sku.getSpecValue();
      image = sku.getImageUrl() == null ? product.getMainImage() : sku.getImageUrl();
      if (skuMapper.reduceStock(skuId, quantity) == 0) {
        throw new BusinessException(product.getName() + " 规格库存不足");
      }
    }
    if (productMapper.reduceStock(product.getId(), quantity) == 0) {
      throw new BusinessException(product.getName() + " 库存不足");
    }
    OrderItem item = new OrderItem();
    item.setProductId(product.getId());
    item.setSkuId(skuId);
    item.setProductName(product.getName());
    item.setProductImage(image);
    item.setSpecName(specName);
    item.setSpecValue(specValue);
    item.setProductPrice(price);
    item.setQuantity(quantity);
    item.setSubtotal(price.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP));
    return item;
  }

  private BigDecimal calculateDiscount(UserCoupon coupon, BigDecimal total) {
    if (coupon.getCouponType() == 1) {
      return coupon.getCouponValue().min(total);
    }
    BigDecimal discounted = total.multiply(BigDecimal.ONE.subtract(coupon.getCouponValue()));
    return discounted.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
  }

  private void attachItems(List<OrderEntity> orders) {
    for (OrderEntity order : orders) {
      order.setItems(orderItemMapper.listByOrder(order.getId()));
    }
  }

  private String generateOrderNo() {
    return DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS").format(LocalDateTime.now())
        + ThreadLocalRandom.current().nextInt(1000, 9999);
  }
}
