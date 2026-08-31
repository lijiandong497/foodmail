package com.tencent.wxcloudrun.util;

import com.tencent.wxcloudrun.config.BusinessException;

import javax.servlet.http.HttpServletRequest;

public final class RequestUtil {
  private RequestUtil() {}

  public static String clientId(HttpServletRequest request) {
    String id = request.getHeader("X-Client-Id");
    return id == null || id.isEmpty() ? "anonymous" : id;
  }

  public static String kitchenId(HttpServletRequest request) {
    String id = request.getHeader("X-Kitchen-Id");
    if (id == null || id.trim().isEmpty()) {
      throw new BusinessException(400, "请先选择厨房");
    }
    return id.trim();
  }

  public static String optionalKitchenId(HttpServletRequest request) {
    String id = request.getHeader("X-Kitchen-Id");
    return id == null ? "" : id.trim();
  }
}
