package com.example.shop.service;

import com.example.shop.common.BusinessException;
import com.example.shop.common.PageResult;
import com.example.shop.dto.CouponSaveRequest;
import com.example.shop.entity.Coupon;
import com.example.shop.entity.UserCoupon;
import com.example.shop.mapper.CouponMapper;
import com.example.shop.mapper.UserCouponMapper;
import com.example.shop.security.AuthContext;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CouponService {
  private final CouponMapper couponMapper;
  private final UserCouponMapper userCouponMapper;

  public CouponService(CouponMapper couponMapper, UserCouponMapper userCouponMapper) {
    this.couponMapper = couponMapper;
    this.userCouponMapper = userCouponMapper;
  }

  public List<Coupon> available() {
    return couponMapper.available();
  }

  @Transactional
  public UserCoupon claim(Long couponId) {
    Long userId = AuthContext.userId();
    Coupon coupon = couponMapper.findByIdForUpdate(couponId);
    if (coupon == null || coupon.getStatus() == 0) {
      throw new BusinessException("优惠券不存在或已停用");
    }
    LocalDateTime now = LocalDateTime.now();
    if (coupon.getStartTime().isAfter(now) || coupon.getEndTime().isBefore(now)) {
      throw new BusinessException("优惠券不在领取时间内");
    }
    if (coupon.getRemainCount() == null || coupon.getRemainCount() <= 0) {
      throw new BusinessException("优惠券已领完");
    }
    if (userCouponMapper.claimedCount(userId, couponId) >= coupon.getPerLimit()) {
      throw new BusinessException("已达到每人限领数量");
    }
    if (couponMapper.decreaseRemain(couponId) == 0) {
      throw new BusinessException("优惠券已领完");
    }
    UserCoupon userCoupon = new UserCoupon();
    userCoupon.setUserId(userId);
    userCoupon.setCouponId(couponId);
    userCouponMapper.insert(userCoupon);
    return userCoupon;
  }

  public List<UserCoupon> mine() {
    return userCouponMapper.mine(AuthContext.userId());
  }

  public List<UserCoupon> usable(BigDecimal amount) {
    return userCouponMapper.usable(AuthContext.userId(), amount == null ? BigDecimal.ZERO : amount);
  }

  public PageResult<Coupon> listAdmin(int page, int pageSize) {
    int safePage = Math.max(page, 1);
    int safeSize = Math.min(Math.max(pageSize, 1), 50);
    return new PageResult<>(couponMapper.countAdmin(), safePage, safeSize, couponMapper.listAdmin((safePage - 1) * safeSize, safeSize));
  }

  public Coupon create(CouponSaveRequest request) {
    Coupon coupon = toCoupon(null, request);
    couponMapper.insert(coupon);
    return coupon;
  }

  public Coupon update(Long id, CouponSaveRequest request) {
    Coupon coupon = toCoupon(id, request);
    if (couponMapper.update(coupon) == 0) {
      throw new BusinessException(404, "优惠券不存在");
    }
    return couponMapper.findById(id);
  }

  private Coupon toCoupon(Long id, CouponSaveRequest request) {
    Coupon coupon = new Coupon();
    coupon.setId(id);
    coupon.setName(request.name());
    coupon.setType(request.type());
    coupon.setValue(request.value());
    coupon.setMinAmount(request.minAmount() == null ? BigDecimal.ZERO : request.minAmount());
    coupon.setTotalCount(request.totalCount());
    coupon.setRemainCount(request.remainCount() == null ? request.totalCount() : request.remainCount());
    coupon.setPerLimit(request.perLimit() == null ? 1 : request.perLimit());
    coupon.setStartTime(request.startTime());
    coupon.setEndTime(request.endTime());
    coupon.setStatus(request.status() == null ? 1 : request.status());
    return coupon;
  }
}
