package com.example.shop.service;

import com.example.shop.common.BusinessException;
import com.example.shop.common.PageResult;
import com.example.shop.dto.ProductSaveRequest;
import com.example.shop.entity.Banner;
import com.example.shop.entity.Category;
import com.example.shop.entity.Product;
import com.example.shop.mapper.BannerMapper;
import com.example.shop.mapper.CategoryMapper;
import com.example.shop.mapper.FavoriteMapper;
import com.example.shop.mapper.ProductImageMapper;
import com.example.shop.mapper.ProductMapper;
import com.example.shop.mapper.ProductSkuMapper;
import com.example.shop.security.AuthContext;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CatalogService {
  private final ProductMapper productMapper;
  private final ProductImageMapper imageMapper;
  private final ProductSkuMapper skuMapper;
  private final CategoryMapper categoryMapper;
  private final BannerMapper bannerMapper;
  private final FavoriteMapper favoriteMapper;

  public CatalogService(ProductMapper productMapper, ProductImageMapper imageMapper, ProductSkuMapper skuMapper,
                        CategoryMapper categoryMapper, BannerMapper bannerMapper, FavoriteMapper favoriteMapper) {
    this.productMapper = productMapper;
    this.imageMapper = imageMapper;
    this.skuMapper = skuMapper;
    this.categoryMapper = categoryMapper;
    this.bannerMapper = bannerMapper;
    this.favoriteMapper = favoriteMapper;
  }

  public PageResult<Product> listProducts(Long categoryId, String keyword, String sort, Integer recommend, Boolean admin, int page, int pageSize) {
    int safePage = Math.max(page, 1);
    int safeSize = Math.min(Math.max(pageSize, 1), 50);
    int offset = (safePage - 1) * safeSize;
    return new PageResult<>(
        productMapper.count(categoryId, keyword, recommend, admin),
        safePage,
        safeSize,
        productMapper.list(categoryId, keyword, sort, recommend, admin, offset, safeSize)
    );
  }

  public Product detail(Long id, boolean publicOnly) {
    Product product = productMapper.findById(id);
    if (product == null || (publicOnly && product.getStatus() != null && product.getStatus() == 0)) {
      throw new BusinessException(404, "商品不存在或已下架");
    }
    product.setImages(imageMapper.listByProduct(id));
    product.setSkus(skuMapper.listByProduct(id));
    return product;
  }

  public List<Category> categories() {
    return categoryMapper.listAll();
  }

  public List<Banner> banners() {
    return bannerMapper.listEnabled();
  }

  public boolean toggleFavorite(Long productId) {
    Long userId = AuthContext.userId();
    if (favoriteMapper.exists(userId, productId) > 0) {
      favoriteMapper.delete(userId, productId);
      return false;
    }
    favoriteMapper.insert(userId, productId);
    return true;
  }

  public boolean isFavorite(Long productId) {
    return favoriteMapper.exists(AuthContext.userId(), productId) > 0;
  }

  public List<Product> favorites() {
    return favoriteMapper.list(AuthContext.userId());
  }

  public Product createProduct(ProductSaveRequest request) {
    Product product = toProduct(null, request);
    productMapper.insert(product);
    return detail(product.getId(), false);
  }

  public Product updateProduct(Long id, ProductSaveRequest request) {
    Product product = toProduct(id, request);
    if (productMapper.update(product) == 0) {
      throw new BusinessException(404, "商品不存在");
    }
    return detail(id, false);
  }

  public void updateStatus(Long id, Integer status) {
    if (productMapper.updateStatus(id, status) == 0) {
      throw new BusinessException(404, "商品不存在");
    }
  }

  private Product toProduct(Long id, ProductSaveRequest request) {
    Product product = new Product();
    product.setId(id);
    product.setCategoryId(request.categoryId());
    product.setName(request.name());
    product.setPrice(request.price());
    product.setOriginalPrice(request.originalPrice());
    product.setStock(request.stock() == null ? 0 : request.stock());
    product.setMainImage(request.mainImage());
    product.setDescription(request.description());
    product.setStatus(request.status() == null ? 1 : request.status());
    product.setIsRecommend(request.isRecommend() == null ? 0 : request.isRecommend());
    return product;
  }
}
