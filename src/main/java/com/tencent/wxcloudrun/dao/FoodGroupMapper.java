package com.tencent.wxcloudrun.dao;

import com.tencent.wxcloudrun.model.FoodGroup;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FoodGroupMapper {
  List<FoodGroup> findAll();

  FoodGroup findById(@Param("id") String id);

  int insert(FoodGroup group);

  int updateName(@Param("id") String id, @Param("name") String name);

  int deleteById(@Param("id") String id);

  int count();
}
