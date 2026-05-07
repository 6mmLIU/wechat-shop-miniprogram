package com.example.shop.mapper;

import com.example.shop.entity.Banner;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface BannerMapper {
  @Select("select * from banner where status = 1 order by sort_order asc, id desc")
  List<Banner> listEnabled();

  @Select("select * from banner order by sort_order asc, id desc limit #{offset}, #{pageSize}")
  List<Banner> listAdmin(@Param("offset") int offset, @Param("pageSize") int pageSize);

  @Select("select count(*) from banner")
  long countAdmin();

  @Insert("""
      insert into banner(title, image_url, link_type, link_id, sort_order, status, created_at, updated_at)
      values(#{title}, #{imageUrl}, #{linkType}, #{linkId}, #{sortOrder}, #{status}, now(), now())
      """)
  @Options(useGeneratedKeys = true, keyProperty = "id")
  void insert(Banner banner);

  @Update("""
      update banner
      set title=#{title}, image_url=#{imageUrl}, link_type=#{linkType}, link_id=#{linkId},
          sort_order=#{sortOrder}, status=#{status}, updated_at=now()
      where id=#{id}
      """)
  int update(Banner banner);

  @Delete("delete from banner where id = #{id}")
  int delete(Long id);
}
