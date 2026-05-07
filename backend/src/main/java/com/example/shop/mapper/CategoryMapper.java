package com.example.shop.mapper;

import com.example.shop.entity.Category;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface CategoryMapper {
  @Select("select * from category order by parent_id asc, sort_order asc, id asc")
  List<Category> listAll();

  @Insert("insert into category(name, parent_id, sort_order, icon, created_at) values(#{name}, #{parentId}, #{sortOrder}, #{icon}, now())")
  @Options(useGeneratedKeys = true, keyProperty = "id")
  void insert(Category category);

  @Update("update category set name=#{name}, parent_id=#{parentId}, sort_order=#{sortOrder}, icon=#{icon} where id=#{id}")
  int update(Category category);

  @Delete("delete from category where id=#{id}")
  int delete(Long id);
}
