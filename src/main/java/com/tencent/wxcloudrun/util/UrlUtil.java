package com.tencent.wxcloudrun.util;

import com.tencent.wxcloudrun.model.Food;
import com.tencent.wxcloudrun.model.OrderItem;

import javax.servlet.http.HttpServletRequest;

public final class UrlUtil {
  private UrlUtil() {}

  public static String publicUrl(HttpServletRequest request, String filename) {
    if (filename == null || filename.isEmpty()) {
      return "";
    }
    if (filename.startsWith("http://") || filename.startsWith("https://") || filename.startsWith("data:")) {
      return filename;
    }
    return request.getScheme() + "://" + request.getServerName() + "/uploads/" + filename;
  }

  public static void attachImageUrl(HttpServletRequest request, Food food) {
    if (food != null) {
      food.setImageUrl(publicUrl(request, food.getImage()));
    }
  }

  public static void attachImageUrl(HttpServletRequest request, OrderItem item) {
    if (item != null) {
      item.setImageUrl(publicUrl(request, item.getImage()));
    }
  }
}
