package com.tencent.wxcloudrun.model;

import lombok.Data;

@Data
public class Kitchen {
  private String id;
  private String name;
  private String inviteCode;
  private String ownerOpenid;
  private Long createdAt;
  private String role;
  private Integer memberCount;
}
