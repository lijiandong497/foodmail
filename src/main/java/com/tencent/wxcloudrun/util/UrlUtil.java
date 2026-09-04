package com.tencent.wxcloudrun.util;

import com.tencent.wxcloudrun.model.Food;
import com.tencent.wxcloudrun.model.Moment;
import com.tencent.wxcloudrun.model.OrderItem;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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
    if (moment == null) {
      return;
    }
    List<String> refs = moment.getImages();
    if (refs == null || refs.isEmpty()) {
      String raw = moment.getImage();
      if (raw == null || raw.isEmpty() || raw.trim().startsWith("[")) {
        moment.setImageUrl("");
        moment.setImageUrls(new ArrayList<>());
        return;
      }
      refs = Collections.singletonList(raw);
      moment.setImages(new ArrayList<>(refs));
    }
    List<String> urls = new ArrayList<>();
    for (String ref : refs) {
      urls.add(publicUrl(request, ref));
    }
    moment.setImageUrls(urls);
    moment.setImageUrl(urls.isEmpty() ? "" : urls.get(0));
  }
}
