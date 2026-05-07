package com.example.shop.mapper;

import com.example.shop.entity.ProductSku;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ProductSkuMapper {
  @Select("select * from product_sku where id = #{id} limit 1")
  ProductSku findById(Long id);

  @Select("select * from product_sku where product_id = #{productId} order by id asc")
  List<ProductSku> listByProduct(Long productId);

  @Update("update product_sku set stock = stock - #{quantity} where id = #{id} and stock >= #{quantity}")
  int reduceStock(@Param("id") Long id, @Param("quantity") Integer quantity);

  @Update("update product_sku set stock = stock + #{quantity} where id = #{id}")
  int restoreStock(@Param("id") Long id, @Param("quantity") Integer quantity);
}
