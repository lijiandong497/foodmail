package com.tencent.wxcloudrun.model;

import lombok.Data;

@Data
public class Moment {
  private String id;
  private String openid;
  private String nickname;
  private String caption;
  private String image;
  private Long createdAt;
  private String imageUrl;
  private Boolean mine;
}
