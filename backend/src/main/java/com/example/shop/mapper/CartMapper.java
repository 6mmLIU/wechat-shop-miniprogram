package com.example.shop.mapper;

import com.example.shop.entity.CartView;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface CartMapper {
  @Select("select id from cart where user_id=#{userId} and product_id=#{productId} and sku_id=#{skuId} limit 1")
  Long findExisting(@Param("userId") Long userId, @Param("productId") Long productId, @Param("skuId") Long skuId);

  @Insert("""
      insert into cart(user_id, product_id, sku_id, quantity, checked, created_at, updated_at)
      values(#{userId}, #{productId}, #{skuId}, #{quantity}, 1, now(), now())
      """)
  @Options(useGeneratedKeys = true, keyProperty = "id")
  int insert(CartView cart);

  @Update("update cart set quantity = quantity + #{quantity}, checked = 1, updated_at = now() where id = #{id}")
  int increase(@Param("id") Long id, @Param("quantity") Integer quantity);

  @Select("""
      select c.*, p.name as product_name, p.main_image as product_image, p.price as product_price,
             p.stock as product_stock, p.status as product_status,
             s.spec_name, s.spec_value, s.price as sku_price, s.stock as sku_stock
      from cart c
      join product p on p.id = c.product_id
      left join product_sku s on s.id = c.sku_id
      where c.user_id = #{userId}
      order by c.updated_at desc
      """)
  List<CartView> list(Long userId);

  @Select("""
      select c.*, p.name as product_name, p.main_image as product_image, p.price as product_price,
             p.stock as product_stock, p.status as product_status,
             s.spec_name, s.spec_value, s.price as sku_price, s.stock as sku_stock
      from cart c
      join product p on p.id = c.product_id
      left join product_sku s on s.id = c.sku_id
      where c.id = #{id} and c.user_id = #{userId}
      limit 1
      """)
  CartView findOwned(@Param("id") Long id, @Param("userId") Long userId);

  @Update("""
      update cart
      set quantity = coalesce(#{quantity}, quantity),
          checked = coalesce(#{checked}, checked),
          updated_at = now()
      where id = #{id} and user_id = #{userId}
      """)
  int update(@Param("id") Long id, @Param("userId") Long userId, @Param("quantity") Integer quantity, @Param("checked") Integer checked);

  @Delete("delete from cart where id = #{id} and user_id = #{userId}")
  int delete(@Param("id") Long id, @Param("userId") Long userId);
}
