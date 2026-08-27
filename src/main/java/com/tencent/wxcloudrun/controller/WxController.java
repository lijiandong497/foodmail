package com.tencent.wxcloudrun.controller;

import com.tencent.wxcloudrun.config.ApiResponse;
import com.tencent.wxcloudrun.service.WxService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class WxController {
  private final WxService wxService;

  public WxController(WxService wxService) {
    this.wxService = wxService;
  }

  @PostMapping("/api/wx/login")
  public ApiResponse login(@RequestBody Map<String, String> body) throws Exception {
    return ApiResponse.ok(wxService.login(body.get("code")));
  }
}
