package com.example.shop.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AdminLogMapper {
  @Insert("""
      insert into admin_log(admin_id, action, target_type, target_id, detail, ip, created_at)
      values(#{adminId}, #{action}, #{targetType}, #{targetId}, #{detail}, #{ip}, now())
      """)
  int insert(@Param("adminId") Long adminId, @Param("action") String action, @Param("targetType") String targetType,
             @Param("targetId") Long targetId, @Param("detail") String detail, @Param("ip") String ip);
}
