package com.example.shop.mapper;

import com.example.shop.entity.Product;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface FavoriteMapper {
  @Select("select count(*) from favorite where user_id=#{userId} and product_id=#{productId}")
  int exists(@Param("userId") Long userId, @Param("productId") Long productId);

  @Insert("insert into favorite(user_id, product_id, created_at) values(#{userId}, #{productId}, now())")
  int insert(@Param("userId") Long userId, @Param("productId") Long productId);

  @Delete("delete from favorite where user_id=#{userId} and product_id=#{productId}")
  int delete(@Param("userId") Long userId, @Param("productId") Long productId);

  @Select("""
      select p.*, c.name as category_name
      from favorite f
      join product p on p.id = f.product_id
      left join category c on c.id = p.category_id
      where f.user_id = #{userId}
      order by f.created_at desc
      """)
  List<Product> list(Long userId);
}
