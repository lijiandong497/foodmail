package com.tencent.wxcloudrun.model;

import lombok.Data;

@Data
public class OrderItem {
  private String orderId;
  private String foodId;
  private String name;
  private String image;
  private String imageUrl;
  private java.math.BigDecimal price;
  private Integer quantity;
}
