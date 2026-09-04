package com.tencent.wxcloudrun.service;

import com.tencent.wxcloudrun.config.BusinessException;
import com.tencent.wxcloudrun.dao.CartMapper;
import com.tencent.wxcloudrun.dao.FoodMapper;
import com.tencent.wxcloudrun.model.CartItem;
import com.tencent.wxcloudrun.model.Food;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class CartService {
  private final CartMapper cartMapper;
  private final FoodMapper foodMapper;
  private final KitchenService kitchenService;

  public CartService(CartMapper cartMapper, FoodMapper foodMapper, KitchenService kitchenService) {
    this.cartMapper = cartMapper;
    this.foodMapper = foodMapper;
    this.kitchenService = kitchenService;
  }

  public List<CartItem> list(String kitchenId, String clientId) {
    kitchenService.requireMember(kitchenId, clientId);
    return mapRows(cartMapper.findByKitchenAndClient(kitchenId, clientId));
  }

  public List<CartItem> add(String kitchenId, String clientId, String foodId, int quantity) {
    kitchenService.requireMember(kitchenId, clientId);
    if (foodId == null || foodId.trim().isEmpty()) {
      throw new BusinessException(400, "缺少 foodId");
    }
    if (quantity <= 0) {
      throw new BusinessException(400, "数量无效");
    }
    if (foodMapper.findByIdInKitchen(kitchenId, foodId) == null) {
      throw new BusinessException(404, "食物不存在");
    }
    cartMapper.upsert(kitchenId, clientId, foodId, quantity);
    return list(kitchenId, clientId);
  }

  public List<CartItem> setQuantity(String kitchenId, String clientId, String foodId, int quantity) {
    kitchenService.requireMember(kitchenId, clientId);
    if (quantity <= 0) {
      cartMapper.deleteItem(kitchenId, clientId, foodId);
    } else {
      List<CartItem> current = list(kitchenId, clientId);
      boolean exists = current.stream().anyMatch(i -> i.getFoodId().equals(foodId));
      if (!exists) {
        throw new BusinessException(404, "购物车中无此商品");
      }
      cartMapper.updateQuantity(kitchenId, clientId, foodId, quantity);
    }
    return list(kitchenId, clientId);
  }

  public List<CartItem> remove(String kitchenId, String clientId, String foodId) {
    kitchenService.requireMember(kitchenId, clientId);
    cartMapper.deleteItem(kitchenId, clientId, foodId);
    return list(kitchenId, clientId);
  }

  public List<CartItem> clear(String kitchenId, String clientId) {
    kitchenService.requireMember(kitchenId, clientId);
    cartMapper.clearByKitchenAndClient(kitchenId, clientId);
    return new ArrayList<>();
  }

  private List<CartItem> mapRows(List<Map<String, Object>> rows) {
    List<CartItem> items = new ArrayList<>();
    for (Map<String, Object> row : rows) {
      CartItem item = new CartItem();
      item.setFoodId(String.valueOf(row.get("foodId")));
      item.setQuantity(((Number) row.get("quantity")).intValue());
      Food food = new Food();
      food.setId(String.valueOf(row.get("id")));
      if (row.get("kitchenId") != null) {
        food.setKitchenId(String.valueOf(row.get("kitchenId")));
      }
      food.setName(String.valueOf(row.get("name")));
      food.setGroupId(String.valueOf(row.get("groupId")));
      food.setImage(String.valueOf(row.get("image")));
      food.setPrice(new BigDecimal(String.valueOf(row.get("price"))));
      food.setDescription(row.get("description") == null ? "" : String.valueOf(row.get("description")));
      food.setCreatedAt(((Number) row.get("createdAt")).longValue());
      item.setFood(food);
      items.add(item);
    }
    return items;
  }
}
