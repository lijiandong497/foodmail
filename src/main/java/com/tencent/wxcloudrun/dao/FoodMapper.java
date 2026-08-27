package com.tencent.wxcloudrun.dao;

import com.tencent.wxcloudrun.model.Food;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FoodMapper {
  List<Food> findAll(@Param("groupId") String groupId);

  Food findById(@Param("id") String id);

  int insert(Food food);

  int update(Food food);

  int deleteById(@Param("id") String id);

  int updateGroupForFoods(@Param("fromGroupId") String fromGroupId, @Param("toGroupId") String toGroupId);
}
