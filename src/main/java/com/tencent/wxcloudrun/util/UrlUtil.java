package com.tencent.wxcloudrun.util;

import com.tencent.wxcloudrun.model.Food;
import com.tencent.wxcloudrun.model.Moment;
import com.tencent.wxcloudrun.model.OrderItem;

import javax.servlet.http.HttpServletRequest;

public final class UrlUtil {
  private UrlUtil() {}

  public static String publicUrl(HttpServletRequest request, String imageRef) {
    if (imageRef == null || imageRef.isEmpty()) {
      return "";
    }
    if (imageRef.startsWith("http://") || imageRef.startsWith("https://") || imageRef.startsWith("data:")
        || imageRef.startsWith("cloud://")) {
      return imageRef;
    }
    String host = request.getScheme() + "://" + request.getServerName();
    if (imageRef.startsWith("img-")) {
      return host + "/api/files/" + imageRef;
    }
    return host + "/uploads/" + imageRef;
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

  public static void attachImageUrl(HttpServletRequest request, Moment moment) {
    if (moment != null) {
      moment.setImageUrl(publicUrl(request, moment.getImage()));
    }
  }
}
