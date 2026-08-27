package com.tencent.wxcloudrun.model;

import lombok.Data;

@Data
public class CartItem {
  private String foodId;
  private Integer quantity;
  private Food food;
}
