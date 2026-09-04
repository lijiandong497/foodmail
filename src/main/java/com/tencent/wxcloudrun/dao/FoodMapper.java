package com.tencent.wxcloudrun.dao;

import com.tencent.wxcloudrun.model.Food;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface FoodMapper {
  List<Food> findAllByKitchenId(@Param("kitchenId") String kitchenId, @Param("groupId") String groupId);

  Food findById(@Param("id") String id);

  Food findByIdInKitchen(@Param("kitchenId") String kitchenId, @Param("id") String id);

  int insert(Food food);

  int update(Food food);

  int deleteById(@Param("id") String id);

  int deleteByIdInKitchen(@Param("kitchenId") String kitchenId, @Param("id") String id);

  int updateGroupForFoods(@Param("kitchenId") String kitchenId, @Param("fromGroupId") String fromGroupId,
      @Param("toGroupId") String toGroupId);

  int deleteByKitchenId(@Param("kitchenId") String kitchenId);
}
