package com.tencent.wxcloudrun.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class Moment {
  private String id;
  private String openid;
  private String nickname;
  private String caption;
  /** 数据库字段：单图路径，或多图 JSON 数组字符串 */
  private String image;
  private Long createdAt;
  /** 解析后的图片引用列表 */
  private List<String> images = new ArrayList<>();
  private String imageUrl;
  private List<String> imageUrls = new ArrayList<>();
  private Boolean mine;
}
