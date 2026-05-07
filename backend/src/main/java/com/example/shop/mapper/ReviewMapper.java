package com.example.shop.mapper;

import com.example.shop.entity.Review;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ReviewMapper {
  @Insert("""
      insert into review(user_id, product_id, order_item_id, rating, content, images, created_at)
      values(#{userId}, #{productId}, #{orderItemId}, #{rating}, #{content}, #{images}, now())
      """)
  @Options(useGeneratedKeys = true, keyProperty = "id")
  void insert(Review review);

  @Select("""
      select r.*, u.nickname, u.avatar_url
      from review r
      left join `user` u on u.id = r.user_id
      where r.product_id = #{productId}
      order by r.created_at desc
      limit #{offset}, #{pageSize}
      """)
  List<Review> listByProduct(@Param("productId") Long productId, @Param("offset") int offset, @Param("pageSize") int pageSize);

  @Select("select count(*) from review where product_id = #{productId}")
  long countByProduct(Long productId);

  @Select("select count(*) from review where product_id = #{productId} and rating >= 4")
  long countGoodByProduct(Long productId);

  @Select("""
      select r.*, u.nickname, u.avatar_url
      from review r
      left join `user` u on u.id = r.user_id
      order by r.created_at desc
      limit #{offset}, #{pageSize}
      """)
  List<Review> listAdmin(@Param("offset") int offset, @Param("pageSize") int pageSize);

  @Select("select count(*) from review")
  long countAdmin();

  @Delete("delete from review where id = #{id}")
  int delete(Long id);
}
