package com.tencent.wxcloudrun.model;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class Order {
  private String id;
  private String kitchenId;
  private String clientId;
  private String clientNickname;
  private List<OrderItem> items;
  private BigDecimal total;
  private Long createdAt;
  private String status;
}
