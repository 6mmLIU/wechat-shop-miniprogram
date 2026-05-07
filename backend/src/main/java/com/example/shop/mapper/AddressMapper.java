package com.example.shop.mapper;

import com.example.shop.entity.Address;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface AddressMapper {
  @Select("select * from address where user_id = #{userId} order by is_default desc, updated_at desc")
  List<Address> list(Long userId);

  @Select("select * from address where id = #{id} and user_id = #{userId} limit 1")
  Address findOwned(@Param("id") Long id, @Param("userId") Long userId);

  @Insert("""
      insert into address(user_id, receiver_name, receiver_phone, province, city, district, detail_address, is_default, created_at, updated_at)
      values(#{userId}, #{receiverName}, #{receiverPhone}, #{province}, #{city}, #{district}, #{detailAddress}, #{isDefault}, now(), now())
      """)
  @Options(useGeneratedKeys = true, keyProperty = "id")
  void insert(Address address);

  @Update("""
      update address
      set receiver_name=#{receiverName}, receiver_phone=#{receiverPhone}, province=#{province}, city=#{city}, district=#{district},
          detail_address=#{detailAddress}, is_default=#{isDefault}, updated_at=now()
      where id=#{id} and user_id=#{userId}
      """)
  int update(Address address);

  @Delete("delete from address where id = #{id} and user_id = #{userId}")
  int delete(@Param("id") Long id, @Param("userId") Long userId);

  @Update("update address set is_default = 0, updated_at = now() where user_id = #{userId}")
  int clearDefault(Long userId);

  @Update("update address set is_default = 1, updated_at = now() where id = #{id} and user_id = #{userId}")
  int setDefault(@Param("id") Long id, @Param("userId") Long userId);
}
