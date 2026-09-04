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
  private final KitchenService kitchenService;

  public FoodGroupService(FoodGroupMapper foodGroupMapper, FoodMapper foodMapper, KitchenService kitchenService) {
    this.foodGroupMapper = foodGroupMapper;
    this.foodMapper = foodMapper;
    this.kitchenService = kitchenService;
  }

  public List<FoodGroup> list(String kitchenId, String openid) {
    kitchenService.requireMember(kitchenId, openid);
    return foodGroupMapper.findAllByKitchenId(kitchenId);
  }

  public FoodGroup create(String kitchenId, String openid, String name) {
    kitchenService.requireOwner(kitchenId, openid);
    if (name == null || name.trim().isEmpty()) {
      throw new BusinessException(400, "分组名称不能为空");
    }
    FoodGroup group = new FoodGroup();
    group.setId(IdUtil.uid("g"));
    group.setKitchenId(kitchenId);
    group.setName(name.trim());
    group.setCreatedAt(System.currentTimeMillis());
    foodGroupMapper.insert(group);
    return group;
  }

  public FoodGroup rename(String kitchenId, String openid, String id, String name) {
    kitchenService.requireOwner(kitchenId, openid);
    if (name == null || name.trim().isEmpty()) {
      throw new BusinessException(400, "分组名称不能为空");
    }
    FoodGroup group = requireGroupInKitchen(kitchenId, id);
    foodGroupMapper.updateName(id, kitchenId, name.trim());
    group.setName(name.trim());
    return group;
  }

  public void delete(String kitchenId, String openid, String id) {
    kitchenService.requireOwner(kitchenId, openid);
    if (foodGroupMapper.countByKitchenId(kitchenId) <= 1) {
      throw new BusinessException(400, "至少保留一个分组");
    }
    FoodGroup group = requireGroupInKitchen(kitchenId, id);
    List<FoodGroup> all = foodGroupMapper.findAllByKitchenId(kitchenId);
    String fallback = all.stream().filter(g -> !g.getId().equals(id)).findFirst().map(FoodGroup::getId).orElse(null);
    if (fallback != null) {
      foodMapper.updateGroupForFoods(kitchenId, id, fallback);
    }
    foodGroupMapper.deleteByIdInKitchen(group.getId(), kitchenId);
  }

  public FoodGroup requireGroupInKitchen(String kitchenId, String groupId) {
    FoodGroup group = foodGroupMapper.findById(groupId);
    if (group == null || !kitchenId.equals(group.getKitchenId())) {
      throw new BusinessException(404, "分组不存在");
    }
    return group;
  }
}
