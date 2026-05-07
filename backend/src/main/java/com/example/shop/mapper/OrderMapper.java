package com.example.shop.mapper;

import com.example.shop.entity.OrderEntity;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface OrderMapper {
  @Insert("""
      insert into orders(order_no, user_id, total_amount, discount_amount, freight_amount, pay_amount, status,
                         receiver_name, receiver_phone, receiver_address, coupon_id, user_coupon_id, remark, created_at, updated_at)
      values(#{orderNo}, #{userId}, #{totalAmount}, #{discountAmount}, #{freightAmount}, #{payAmount}, #{status},
             #{receiverName}, #{receiverPhone}, #{receiverAddress}, #{couponId}, #{userCouponId}, #{remark}, now(), now())
      """)
  @Options(useGeneratedKeys = true, keyProperty = "id")
  void insert(OrderEntity order);

  @Select("select * from orders where id=#{id} limit 1")
  OrderEntity findById(Long id);

  @Select("select * from orders where id=#{id} and user_id=#{userId} limit 1")
  OrderEntity findOwned(@Param("id") Long id, @Param("userId") Long userId);

  @Select("""
      <script>
      select * from orders
      where user_id = #{userId}
      <if test="status != null">and status = #{status}</if>
      order by created_at desc
      limit #{offset}, #{pageSize}
      </script>
      """)
  List<OrderEntity> listByUser(@Param("userId") Long userId, @Param("status") Integer status,
                               @Param("offset") int offset, @Param("pageSize") int pageSize);

  @Select("""
      <script>
      select count(*) from orders
      where user_id = #{userId}
      <if test="status != null">and status = #{status}</if>
      </script>
      """)
  long countByUser(@Param("userId") Long userId, @Param("status") Integer status);

  @Select("""
      <script>
      select * from orders
      <where>
        <if test="status != null">and status = #{status}</if>
        <if test="keyword != null and keyword != ''">
          and (order_no like concat('%', #{keyword}, '%') or receiver_name like concat('%', #{keyword}, '%') or receiver_phone like concat('%', #{keyword}, '%'))
        </if>
      </where>
      order by created_at desc
      limit #{offset}, #{pageSize}
      </script>
      """)
  List<OrderEntity> listAdmin(@Param("status") Integer status, @Param("keyword") String keyword,
                              @Param("offset") int offset, @Param("pageSize") int pageSize);

  @Select("""
      <script>
      select count(*) from orders
      <where>
        <if test="status != null">and status = #{status}</if>
        <if test="keyword != null and keyword != ''">
          and (order_no like concat('%', #{keyword}, '%') or receiver_name like concat('%', #{keyword}, '%') or receiver_phone like concat('%', #{keyword}, '%'))
        </if>
      </where>
      </script>
      """)
  long countAdmin(@Param("status") Integer status, @Param("keyword") String keyword);

  @Update("update orders set status=1, pay_time=now(), updated_at=now() where id=#{id} and user_id=#{userId} and status=0")
  int markPaid(@Param("id") Long id, @Param("userId") Long userId);

  @Update("update orders set status=4, cancel_time=now(), updated_at=now() where id=#{id} and user_id=#{userId} and status=0")
  int cancelOwned(@Param("id") Long id, @Param("userId") Long userId);

  @Update("""
      update orders
      set status=2, tracking_number=#{trackingNumber}, logistics_company=#{logisticsCompany},
          logistics_trace=#{logisticsTrace}, ship_time=now(), updated_at=now()
      where id=#{id} and status=1
      """)
  int ship(@Param("id") Long id, @Param("trackingNumber") String trackingNumber,
           @Param("logisticsCompany") String logisticsCompany, @Param("logisticsTrace") String logisticsTrace);

  @Update("update orders set status=3, receive_time=now(), updated_at=now() where id=#{id} and user_id=#{userId} and status=2")
  int receive(@Param("id") Long id, @Param("userId") Long userId);

  @Select("select count(*) from orders where date(created_at) = curdate()")
  long todayOrders();

  @Select("select coalesce(sum(pay_amount), 0) from orders where status in (1,2,3) and date(pay_time) = curdate()")
  BigDecimal todaySales();

  @Select("select count(*) from orders where status = 1")
  long pendingShip();

  @Select("""
      with recursive date_range as (
        select date_sub(curdate(), interval 89 day) as trend_date
        union all
        select date_add(trend_date, interval 1 day)
        from date_range
        where trend_date < curdate()
      ),
      order_daily as (
        select date(created_at) as trend_date, count(*) as orders
        from orders
        where created_at >= date_sub(curdate(), interval 89 day)
        group by date(created_at)
      ),
      sales_daily as (
        select date(pay_time) as trend_date, coalesce(sum(pay_amount), 0) as sales
        from orders
        where status in (1, 2, 3)
          and pay_time is not null
          and pay_time >= date_sub(curdate(), interval 89 day)
        group by date(pay_time)
      )
      select date_format(d.trend_date, '%Y-%m-%d') as date,
             coalesce(o.orders, 0) as orders,
             coalesce(s.sales, 0) as sales
      from date_range d
      left join order_daily o on o.trend_date = d.trend_date
      left join sales_daily s on s.trend_date = d.trend_date
      order by d.trend_date
      """)
  List<Map<String, Object>> salesTrend();
}
