package com.tencent.wxcloudrun.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class Food {
  private String id;
  private String kitchenId;
  private String name;
  private String groupId;
  private String image;
  private BigDecimal price;
  private String description;
  private Long createdAt;
  private String imageUrl;
}
