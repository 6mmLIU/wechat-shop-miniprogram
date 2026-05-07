package com.example.shop.mapper;

import com.example.shop.entity.Coupon;
import java.util.List;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface CouponMapper {
  @Select("""
      select * from coupon
      where status = 1 and remain_count > 0 and now() between start_time and end_time
      order by min_amount asc, value desc
      """)
  List<Coupon> available();

  @Select("select * from coupon where id=#{id} limit 1")
  Coupon findById(Long id);

  @Select("select * from coupon where id=#{id} for update")
  Coupon findByIdForUpdate(Long id);

  @Update("update coupon set remain_count = remain_count - 1 where id = #{id} and remain_count > 0")
  int decreaseRemain(Long id);

  @Update("update coupon set remain_count = remain_count + 1 where id = #{id} and remain_count < total_count")
  int increaseRemain(Long id);

  @Select("select * from coupon order by created_at desc limit #{offset}, #{pageSize}")
  List<Coupon> listAdmin(@Param("offset") int offset, @Param("pageSize") int pageSize);

  @Select("select count(*) from coupon")
  long countAdmin();

  @Insert("""
      insert into coupon(name, type, value, min_amount, total_count, remain_count, per_limit, start_time, end_time, status, created_at)
      values(#{name}, #{type}, #{value}, #{minAmount}, #{totalCount}, #{remainCount}, #{perLimit}, #{startTime}, #{endTime}, #{status}, now())
      """)
  @Options(useGeneratedKeys = true, keyProperty = "id")
  void insert(Coupon coupon);

  @Update("""
      update coupon
      set name=#{name}, type=#{type}, value=#{value}, min_amount=#{minAmount}, total_count=#{totalCount},
          remain_count=#{remainCount}, per_limit=#{perLimit}, start_time=#{startTime}, end_time=#{endTime}, status=#{status}
      where id=#{id}
      """)
  int update(Coupon coupon);
}
