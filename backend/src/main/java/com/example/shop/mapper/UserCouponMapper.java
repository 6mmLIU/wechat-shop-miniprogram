package com.example.shop.mapper;

import com.example.shop.entity.UserCoupon;
import java.math.BigDecimal;
import java.util.List;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserCouponMapper {
  @Select("select count(*) from user_coupon where user_id = #{userId} and coupon_id = #{couponId}")
  int claimedCount(@Param("userId") Long userId, @Param("couponId") Long couponId);

  @Insert("insert into user_coupon(user_id, coupon_id, status, created_at) values(#{userId}, #{couponId}, 0, now())")
  @Options(useGeneratedKeys = true, keyProperty = "id")
  void insert(UserCoupon userCoupon);

  @Select("""
      select uc.*, c.name as coupon_name, c.type as coupon_type, c.value as coupon_value, c.min_amount, c.end_time
      from user_coupon uc
      join coupon c on c.id = uc.coupon_id
      where uc.user_id = #{userId}
      order by uc.created_at desc
      """)
  List<UserCoupon> mine(Long userId);

  @Select("""
      select uc.*, c.name as coupon_name, c.type as coupon_type, c.value as coupon_value, c.min_amount, c.end_time
      from user_coupon uc
      join coupon c on c.id = uc.coupon_id
      where uc.user_id = #{userId} and uc.status = 0 and c.status = 1 and now() between c.start_time and c.end_time
        and c.min_amount <= #{amount}
      order by c.value desc
      """)
  List<UserCoupon> usable(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

  @Select("""
      select uc.*, c.name as coupon_name, c.type as coupon_type, c.value as coupon_value, c.min_amount, c.end_time
      from user_coupon uc
      join coupon c on c.id = uc.coupon_id
      where uc.id = #{id} and uc.user_id = #{userId}
      for update
      """)
  UserCoupon findOwnedForUpdate(@Param("id") Long id, @Param("userId") Long userId);

  @Update("update user_coupon set status = 1, order_id = #{orderId}, used_time = now() where id = #{id} and status = 0")
  int markUsed(@Param("id") Long id, @Param("orderId") Long orderId);

  @Update("update user_coupon set status = 0, order_id = null, used_time = null where id = #{id} and status = 1")
  int release(Long id);
}
