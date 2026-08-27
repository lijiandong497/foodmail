package com.tencent.wxcloudrun.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tencent.wxcloudrun.config.BusinessException;
import com.tencent.wxcloudrun.dao.WxUserMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Service
public class WxService {
  private final WxUserMapper wxUserMapper;
  private final String appId;
  private final String appSecret;
  private final ObjectMapper objectMapper = new ObjectMapper();

  public WxService(WxUserMapper wxUserMapper,
      @Value("${wx.appid}") String appId,
      @Value("${wx.secret}") String appSecret) {
    this.wxUserMapper = wxUserMapper;
    this.appId = appId;
    this.appSecret = appSecret;
  }

  public Map<String, String> login(String code) throws Exception {
    if (code == null || code.trim().isEmpty()) {
      throw new BusinessException(400, "缺少 code");
    }
    if (appId == null || appId.isEmpty() || appSecret == null || appSecret.isEmpty()) {
      throw new BusinessException(500, "服务端未配置微信 AppID / AppSecret");
    }
    String url = "https://api.weixin.qq.com/sns/jscode2session?appid="
        + URLEncoder.encode(appId, "UTF-8")
        + "&secret=" + URLEncoder.encode(appSecret, "UTF-8")
        + "&js_code=" + URLEncoder.encode(code, "UTF-8")
        + "&grant_type=authorization_code";
    HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
    conn.setRequestMethod("GET");
    InputStream in = conn.getInputStream();
    JsonNode data = objectMapper.readTree(in);
    if (data.has("errcode") && data.get("errcode").asInt() != 0) {
      throw new BusinessException(400, data.path("errmsg").asText("微信登录失败"));
    }
    String openid = data.path("openid").asText(null);
    if (openid == null || openid.isEmpty()) {
      throw new BusinessException(500, "未获取到 openid");
    }
    String sessionKey = data.path("session_key").asText("");
    wxUserMapper.upsert(openid, sessionKey, System.currentTimeMillis());
    Map<String, String> result = new HashMap<>();
    result.put("openid", openid);
    result.put("clientId", openid);
    return result;
  }
}
