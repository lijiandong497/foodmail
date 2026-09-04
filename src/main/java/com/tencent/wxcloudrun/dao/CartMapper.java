package com.tencent.wxcloudrun.dao;

import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface CartMapper {
  List<Map<String, Object>> findByKitchenAndClient(@Param("kitchenId") String kitchenId,
      @Param("clientId") String clientId);

  int upsert(@Param("kitchenId") String kitchenId, @Param("clientId") String clientId,
      @Param("foodId") String foodId, @Param("quantity") int quantity);

  int updateQuantity(@Param("kitchenId") String kitchenId, @Param("clientId") String clientId,
      @Param("foodId") String foodId, @Param("quantity") int quantity);

  int deleteItem(@Param("kitchenId") String kitchenId, @Param("clientId") String clientId,
      @Param("foodId") String foodId);

  int clearByKitchenAndClient(@Param("kitchenId") String kitchenId, @Param("clientId") String clientId);

  int clearByKitchenId(@Param("kitchenId") String kitchenId);

  int deleteByFoodId(@Param("kitchenId") String kitchenId, @Param("foodId") String foodId);
}
