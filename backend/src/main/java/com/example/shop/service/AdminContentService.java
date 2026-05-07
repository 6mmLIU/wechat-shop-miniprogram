package com.example.shop.service;

import com.example.shop.common.BusinessException;
import com.example.shop.common.PageResult;
import com.example.shop.dto.BannerSaveRequest;
import com.example.shop.entity.Banner;
import com.example.shop.entity.User;
import com.example.shop.mapper.BannerMapper;
import com.example.shop.mapper.UserMapper;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AdminContentService {
  private final BannerMapper bannerMapper;
  private final UserMapper userMapper;

  public AdminContentService(BannerMapper bannerMapper, UserMapper userMapper) {
    this.bannerMapper = bannerMapper;
    this.userMapper = userMapper;
  }

  public PageResult<Banner> listBanners(int page, int pageSize) {
    int safePage = Math.max(page, 1);
    int safeSize = Math.min(Math.max(pageSize, 1), 50);
    return new PageResult<>(bannerMapper.countAdmin(), safePage, safeSize, bannerMapper.listAdmin((safePage - 1) * safeSize, safeSize));
  }

  public Banner createBanner(BannerSaveRequest request) {
    Banner banner = toBanner(null, request);
    bannerMapper.insert(banner);
    return banner;
  }

  public Banner updateBanner(Long id, BannerSaveRequest request) {
    Banner banner = toBanner(id, request);
    if (bannerMapper.update(banner) == 0) {
      throw new BusinessException(404, "Banner 不存在");
    }
    return banner;
  }

  public void deleteBanner(Long id) {
    if (bannerMapper.delete(id) == 0) {
      throw new BusinessException(404, "Banner 不存在");
    }
  }

  public PageResult<User> listUsers(String keyword, int page, int pageSize) {
    int safePage = Math.max(page, 1);
    int safeSize = Math.min(Math.max(pageSize, 1), 50);
    List<User> records = userMapper.listAdmin(keyword, (safePage - 1) * safeSize, safeSize);
    return new PageResult<>(userMapper.countAdmin(keyword), safePage, safeSize, records);
  }

  public void setUserStatus(Long id, Integer status) {
    if (userMapper.setStatus(id, status) == 0) {
      throw new BusinessException(404, "用户不存在");
    }
  }

  private Banner toBanner(Long id, BannerSaveRequest request) {
    Banner banner = new Banner();
    banner.setId(id);
    banner.setTitle(request.title());
    banner.setImageUrl(request.imageUrl());
    banner.setLinkType(request.linkType());
    banner.setLinkId(request.linkId());
    banner.setSortOrder(request.sortOrder() == null ? 0 : request.sortOrder());
    banner.setStatus(request.status() == null ? 1 : request.status());
    return banner;
  }
}
