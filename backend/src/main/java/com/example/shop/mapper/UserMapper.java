package com.example.shop.mapper;

import com.example.shop.entity.User;
import java.util.List;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserMapper {
  @Select("select * from `user` where open_id = #{openId} limit 1")
  User findByOpenId(String openId);

  @Select("select * from `user` where id = #{id} limit 1")
  User findById(Long id);

  @Insert("""
      insert into `user`(open_id, nickname, avatar_url, phone, role, status, created_at, updated_at)
      values(#{openId}, #{nickname}, #{avatarUrl}, #{phone}, #{role}, #{status}, now(), now())
      """)
  @Options(useGeneratedKeys = true, keyProperty = "id")
  void insert(User user);

  @Update("""
      update `user`
      set nickname = coalesce(#{nickname}, nickname),
          avatar_url = coalesce(#{avatarUrl}, avatar_url),
          phone = coalesce(#{phone}, phone),
          updated_at = now()
      where id = #{id}
      """)
  int updateProfile(@Param("id") Long id, @Param("nickname") String nickname, @Param("avatarUrl") String avatarUrl, @Param("phone") String phone);

  @Select("""
      <script>
      select * from `user`
      <where>
        <if test="keyword != null and keyword != ''">
          and (nickname like concat('%', #{keyword}, '%') or phone like concat('%', #{keyword}, '%') or open_id like concat('%', #{keyword}, '%'))
        </if>
      </where>
      order by created_at desc
      limit #{offset}, #{pageSize}
      </script>
      """)
  List<User> listAdmin(@Param("keyword") String keyword, @Param("offset") int offset, @Param("pageSize") int pageSize);

  @Select("""
      <script>
      select count(*) from `user`
      <where>
        <if test="keyword != null and keyword != ''">
          and (nickname like concat('%', #{keyword}, '%') or phone like concat('%', #{keyword}, '%') or open_id like concat('%', #{keyword}, '%'))
        </if>
      </where>
      </script>
      """)
  long countAdmin(@Param("keyword") String keyword);

  @Update("update `user` set status = #{status}, updated_at = now() where id = #{id}")
  int setStatus(@Param("id") Long id, @Param("status") Integer status);
}
