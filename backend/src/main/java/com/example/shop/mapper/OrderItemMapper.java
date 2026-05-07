package com.example.shop.mapper;

import com.example.shop.entity.OrderItem;
import java.util.List;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface OrderItemMapper {
  @Insert("""
      insert into order_item(order_id, product_id, sku_id, product_name, product_image, spec_name, spec_value, product_price, quantity, subtotal, is_reviewed)
      values(#{orderId}, #{productId}, #{skuId}, #{productName}, #{productImage}, #{specName}, #{specValue}, #{productPrice}, #{quantity}, #{subtotal}, 0)
      """)
  @Options(useGeneratedKeys = true, keyProperty = "id")
  void insert(OrderItem item);

  @Select("select * from order_item where order_id = #{orderId} order by id asc")
  List<OrderItem> listByOrder(Long orderId);

  @Select("""
      select oi.* from order_item oi
      join orders o on o.id = oi.order_id
      where oi.id = #{id} and o.user_id = #{userId}
      limit 1
      """)
  OrderItem findOwned(@Param("id") Long id, @Param("userId") Long userId);

  @Select("""
      select o.* from orders o
      join order_item oi on oi.order_id = o.id
      where oi.id = #{orderItemId}
      limit 1
      """)
  com.example.shop.entity.OrderEntity findOrderByItem(Long orderItemId);

  @Update("update order_item set is_reviewed = 1 where id = #{id} and is_reviewed = 0")
  int markReviewed(Long id);
}
