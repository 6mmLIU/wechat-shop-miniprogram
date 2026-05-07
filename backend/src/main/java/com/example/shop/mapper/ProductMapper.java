package com.example.shop.mapper;

import com.example.shop.entity.Product;
import java.util.List;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ProductMapper {
  @Select("""
      <script>
      select p.*, c.name as category_name
      from product p
      left join category c on c.id = p.category_id
      <where>
        <if test="admin == null or admin == false">and p.status = 1</if>
        <if test="categoryId != null">and p.category_id = #{categoryId}</if>
        <if test="recommend != null">and p.is_recommend = #{recommend}</if>
        <if test="keyword != null and keyword != ''">and p.name like concat('%', #{keyword}, '%')</if>
      </where>
      <choose>
        <when test="sort == 'price_asc'">order by p.price asc, p.id desc</when>
        <when test="sort == 'price_desc'">order by p.price desc, p.id desc</when>
        <when test="sort == 'sales'">order by p.sales desc, p.id desc</when>
        <when test="sort == 'new'">order by p.created_at desc, p.id desc</when>
        <otherwise>order by p.is_recommend desc, p.sales desc, p.id desc</otherwise>
      </choose>
      limit #{offset}, #{pageSize}
      </script>
      """)
  List<Product> list(@Param("categoryId") Long categoryId, @Param("keyword") String keyword, @Param("sort") String sort,
                     @Param("recommend") Integer recommend, @Param("admin") Boolean admin,
                     @Param("offset") int offset, @Param("pageSize") int pageSize);

  @Select("""
      <script>
      select count(*)
      from product p
      <where>
        <if test="admin == null or admin == false">and p.status = 1</if>
        <if test="categoryId != null">and p.category_id = #{categoryId}</if>
        <if test="recommend != null">and p.is_recommend = #{recommend}</if>
        <if test="keyword != null and keyword != ''">and p.name like concat('%', #{keyword}, '%')</if>
      </where>
      </script>
      """)
  long count(@Param("categoryId") Long categoryId, @Param("keyword") String keyword, @Param("recommend") Integer recommend,
             @Param("admin") Boolean admin);

  @Select("""
      select p.*, c.name as category_name
      from product p
      left join category c on c.id = p.category_id
      where p.id = #{id}
      limit 1
      """)
  Product findById(Long id);

  @Insert("""
      insert into product(category_id, name, price, original_price, stock, sales, main_image, description, status, is_recommend, created_at, updated_at)
      values(#{categoryId}, #{name}, #{price}, #{originalPrice}, #{stock}, 0, #{mainImage}, #{description}, #{status}, #{isRecommend}, now(), now())
      """)
  @Options(useGeneratedKeys = true, keyProperty = "id")
  void insert(Product product);

  @Update("""
      update product
      set category_id=#{categoryId}, name=#{name}, price=#{price}, original_price=#{originalPrice}, stock=#{stock},
          main_image=#{mainImage}, description=#{description}, status=#{status}, is_recommend=#{isRecommend}, updated_at=now()
      where id=#{id}
      """)
  int update(Product product);

  @Update("update product set status=#{status}, updated_at=now() where id=#{id}")
  int updateStatus(@Param("id") Long id, @Param("status") Integer status);

  @Update("update product set stock = stock - #{quantity}, updated_at = now() where id = #{id} and stock >= #{quantity}")
  int reduceStock(@Param("id") Long id, @Param("quantity") Integer quantity);

  @Update("update product set stock = stock + #{quantity}, updated_at = now() where id = #{id}")
  int restoreStock(@Param("id") Long id, @Param("quantity") Integer quantity);

  @Update("update product set sales = sales + #{quantity}, updated_at = now() where id = #{id}")
  int increaseSales(@Param("id") Long id, @Param("quantity") Integer quantity);
}
