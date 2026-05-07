package com.example.shop.service;

import com.example.shop.common.BusinessException;
import com.example.shop.common.PageResult;
import com.example.shop.dto.ReviewRequest;
import com.example.shop.entity.OrderEntity;
import com.example.shop.entity.OrderItem;
import com.example.shop.entity.Review;
import com.example.shop.mapper.OrderItemMapper;
import com.example.shop.mapper.ReviewMapper;
import com.example.shop.security.AuthContext;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewService {
  private final ReviewMapper reviewMapper;
  private final OrderItemMapper orderItemMapper;

  public ReviewService(ReviewMapper reviewMapper, OrderItemMapper orderItemMapper) {
    this.reviewMapper = reviewMapper;
    this.orderItemMapper = orderItemMapper;
  }

  @Transactional
  public Review create(ReviewRequest request) {
    Long userId = AuthContext.userId();
    OrderItem item = orderItemMapper.findOwned(request.orderItemId(), userId);
    if (item == null) {
      throw new BusinessException("订单商品不存在");
    }
    OrderEntity order = orderItemMapper.findOrderByItem(request.orderItemId());
    if (order == null || order.getStatus() != 3) {
      throw new BusinessException("订单完成后才能评价");
    }
    if (item.getIsReviewed() != null && item.getIsReviewed() == 1) {
      throw new BusinessException("该商品已评价");
    }
    Review review = new Review();
    review.setUserId(userId);
    review.setProductId(item.getProductId());
    review.setOrderItemId(item.getId());
    review.setRating(request.rating());
    review.setContent(request.content());
    review.setImages(request.images());
    reviewMapper.insert(review);
    orderItemMapper.markReviewed(item.getId());
    return review;
  }

  public Map<String, Object> productReviews(Long productId, int page, int pageSize) {
    int safePage = Math.max(page, 1);
    int safeSize = Math.min(Math.max(pageSize, 1), 50);
    long total = reviewMapper.countByProduct(productId);
    long good = reviewMapper.countGoodByProduct(productId);
    BigDecimal goodRate = total == 0
        ? BigDecimal.ZERO
        : BigDecimal.valueOf(good).multiply(BigDecimal.valueOf(100)).divide(BigDecimal.valueOf(total), 1, RoundingMode.HALF_UP);
    return Map.of(
        "goodRate", goodRate,
        "page", new PageResult<>(total, safePage, safeSize, reviewMapper.listByProduct(productId, (safePage - 1) * safeSize, safeSize))
    );
  }

  public PageResult<Review> listAdmin(int page, int pageSize) {
    int safePage = Math.max(page, 1);
    int safeSize = Math.min(Math.max(pageSize, 1), 50);
    return new PageResult<>(reviewMapper.countAdmin(), safePage, safeSize, reviewMapper.listAdmin((safePage - 1) * safeSize, safeSize));
  }

  public void delete(Long id) {
    if (reviewMapper.delete(id) == 0) {
      throw new BusinessException(404, "评价不存在");
    }
  }
}
