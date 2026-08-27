package com.tencent.wxcloudrun.config;

import lombok.Data;

@Data
public final class ApiResponse {
  private Integer code;
  private String message;
  private Object data;

  private ApiResponse(int code, String message, Object data) {
    this.code = code;
    this.message = message;
    this.data = data;
  }

  public static ApiResponse ok(Object data) {
    return new ApiResponse(0, "ok", data);
  }

  public static ApiResponse fail(int code, String message) {
    return new ApiResponse(code, message, null);
  }
}
