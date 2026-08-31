package com.tencent.wxcloudrun.model;

import lombok.Data;

@Data
public class FoodGroup {
  private String id;
  private String kitchenId;
  private String name;
  private Long createdAt;
}
