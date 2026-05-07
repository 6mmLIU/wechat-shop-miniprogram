package com.example.shop.mapper;

import com.example.shop.entity.ProductImage;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ProductImageMapper {
  @Select("select * from product_image where product_id = #{productId} order by sort_order asc, id asc")
  List<ProductImage> listByProduct(Long productId);
}
