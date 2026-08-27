package com.tencent.wxcloudrun.model;

import lombok.Data;

@Data
public class StoredFile {
  private String id;
  private String contentType;
  private byte[] data;
  private Long createdAt;
}
