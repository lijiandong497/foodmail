package com.tencent.wxcloudrun.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class KitchenMember {
  private Long id;
  private String kitchenId;
  private String openid;
  private String nickname;
  private String role;
  private BigDecimal balance;
  private Long joinedAt;
}
