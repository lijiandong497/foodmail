package com.tencent.wxcloudrun.util;

import java.util.UUID;

public final class IdUtil {
  private IdUtil() {}

  public static String uid(String prefix) {
    return prefix + "-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 6);
  }
}
