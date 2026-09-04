package com.tencent.wxcloudrun.dao;

import com.tencent.wxcloudrun.model.FoodGroup;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface FoodGroupMapper {
  List<FoodGroup> findAllByKitchenId(@Param("kitchenId") String kitchenId);

  FoodGroup findById(@Param("id") String id);

  int insert(FoodGroup group);

  int updateName(@Param("id") String id, @Param("kitchenId") String kitchenId, @Param("name") String name);

  int deleteById(@Param("id") String id);

  int deleteByIdInKitchen(@Param("id") String id, @Param("kitchenId") String kitchenId);

  int countByKitchenId(@Param("kitchenId") String kitchenId);

  int deleteByKitchenId(@Param("kitchenId") String kitchenId);
}
