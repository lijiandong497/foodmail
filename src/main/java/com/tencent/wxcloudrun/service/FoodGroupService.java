package com.tencent.wxcloudrun.service;

import com.tencent.wxcloudrun.config.BusinessException;
import com.tencent.wxcloudrun.dao.FoodGroupMapper;
import com.tencent.wxcloudrun.dao.FoodMapper;
import com.tencent.wxcloudrun.model.FoodGroup;
import com.tencent.wxcloudrun.util.IdUtil;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FoodGroupService {
  private final FoodGroupMapper foodGroupMapper;
  private final FoodMapper foodMapper;

  public FoodGroupService(FoodGroupMapper foodGroupMapper, FoodMapper foodMapper) {
    this.foodGroupMapper = foodGroupMapper;
    this.foodMapper = foodMapper;
  }

  public List<FoodGroup> list() {
    return foodGroupMapper.findAll();
  }

  public FoodGroup create(String name) {
    if (name == null || name.trim().isEmpty()) {
      throw new BusinessException(400, "分组名称不能为空");
    }
    FoodGroup group = new FoodGroup();
    group.setId(IdUtil.uid("g"));
    group.setName(name.trim());
    group.setCreatedAt(System.currentTimeMillis());
    foodGroupMapper.insert(group);
    return group;
  }

  public FoodGroup rename(String id, String name) {
    if (name == null || name.trim().isEmpty()) {
      throw new BusinessException(400, "分组名称不能为空");
    }
    FoodGroup group = foodGroupMapper.findById(id);
    if (group == null) {
      throw new BusinessException(404, "分组不存在");
    }
    foodGroupMapper.updateName(id, name.trim());
    group.setName(name.trim());
    return group;
  }

  public void delete(String id) {
    if (foodGroupMapper.count() <= 1) {
      throw new BusinessException(400, "至少保留一个分组");
    }
    FoodGroup group = foodGroupMapper.findById(id);
    if (group == null) {
      throw new BusinessException(404, "分组不存在");
    }
    List<FoodGroup> all = foodGroupMapper.findAll();
    String fallback = all.stream().filter(g -> !g.getId().equals(id)).findFirst().map(FoodGroup::getId).orElse(null);
    if (fallback != null) {
      foodMapper.updateGroupForFoods(id, fallback);
    }
    foodGroupMapper.deleteById(id);
  }
}
