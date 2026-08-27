package com.tencent.wxcloudrun.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface CartMapper {
  List<Map<String, Object>> findByClientId(@Param("clientId") String clientId);

  int upsert(@Param("clientId") String clientId, @Param("foodId") String foodId, @Param("quantity") int quantity);

  int updateQuantity(@Param("clientId") String clientId, @Param("foodId") String foodId, @Param("quantity") int quantity);

  int deleteItem(@Param("clientId") String clientId, @Param("foodId") String foodId);

  int clear(@Param("clientId") String clientId);

  int deleteByFoodId(@Param("foodId") String foodId);
}
