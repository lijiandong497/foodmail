package com.tencent.wxcloudrun.controller;

import com.tencent.wxcloudrun.config.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class HealthController {

  @Value("${wx.appid:}")
  private String appId;

  @Value("${wx.secret:}")
  private String appSecret;

  @GetMapping("/api/health")
  public ApiResponse health() {
    Map<String, Object> data = new HashMap<>();
    data.put("status", "up");
    data.put("wxConfigured", appId != null && !appId.isEmpty() && appSecret != null && !appSecret.isEmpty());
    return ApiResponse.ok(data);
  }
}
