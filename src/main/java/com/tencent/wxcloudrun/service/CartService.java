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

  public CartService(CartMapper cartMapper, FoodMapper foodMapper) {
    this.cartMapper = cartMapper;
    this.foodMapper = foodMapper;
  }

  public List<CartItem> list(String clientId) {
    List<Map<String, Object>> rows = cartMapper.findByClientId(clientId);
    List<CartItem> items = new ArrayList<>();
    for (Map<String, Object> row : rows) {
      CartItem item = new CartItem();
      item.setFoodId(String.valueOf(row.get("foodId")));
      item.setQuantity(((Number) row.get("quantity")).intValue());
      Food food = new Food();
      food.setId(String.valueOf(row.get("id")));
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

  public List<CartItem> add(String clientId, String foodId, int quantity) {
    if (foodId == null || foodId.trim().isEmpty()) {
      throw new BusinessException(400, "缺少 foodId");
    }
    if (quantity <= 0) {
      throw new BusinessException(400, "数量无效");
    }
    if (foodMapper.findById(foodId) == null) {
      throw new BusinessException(404, "食物不存在");
    }
    cartMapper.upsert(clientId, foodId, quantity);
    return list(clientId);
  }

  public List<CartItem> setQuantity(String clientId, String foodId, int quantity) {
    if (quantity <= 0) {
      cartMapper.deleteItem(clientId, foodId);
    } else {
      List<CartItem> current = list(clientId);
      boolean exists = current.stream().anyMatch(i -> i.getFoodId().equals(foodId));
      if (!exists) {
        throw new BusinessException(404, "购物车中无此商品");
      }
      cartMapper.updateQuantity(clientId, foodId, quantity);
    }
    return list(clientId);
  }

  public List<CartItem> remove(String clientId, String foodId) {
    cartMapper.deleteItem(clientId, foodId);
    return list(clientId);
  }

  public List<CartItem> clear(String clientId) {
    cartMapper.clear(clientId);
    return new ArrayList<>();
  }
}
