package com.tencent.wxcloudrun.controller;

import com.tencent.wxcloudrun.config.ApiResponse;
import com.tencent.wxcloudrun.model.Kitchen;
import com.tencent.wxcloudrun.model.KitchenMember;
import com.tencent.wxcloudrun.service.KitchenService;
import com.tencent.wxcloudrun.util.RequestUtil;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/kitchens")
public class KitchenController {
  private final KitchenService kitchenService;

  public KitchenController(KitchenService kitchenService) {
    this.kitchenService = kitchenService;
  }

  @GetMapping("/mine")
  public ApiResponse mine(HttpServletRequest request) {
    return ApiResponse.ok(kitchenService.listMine(RequestUtil.clientId(request)));
  }

  @GetMapping("/{id}")
  public ApiResponse get(@PathVariable String id, HttpServletRequest request) {
    return ApiResponse.ok(kitchenService.getForMember(id, RequestUtil.clientId(request)));
  }

  @PostMapping
  public ApiResponse create(@RequestBody Map<String, String> body, HttpServletRequest request) {
    return ApiResponse.ok(kitchenService.create(RequestUtil.clientId(request), body.get("name")));
  }

  @PostMapping("/join")
  public ApiResponse join(@RequestBody Map<String, String> body, HttpServletRequest request) {
    return ApiResponse.ok(kitchenService.joinById(RequestUtil.clientId(request), body.get("kitchenId")));
  }

  @GetMapping("/{id}/preview")
  public ApiResponse preview(@PathVariable String id) {
    return ApiResponse.ok(kitchenService.preview(id));
  }

  @PostMapping("/{id}/join")
  public ApiResponse joinByPath(@PathVariable String id, HttpServletRequest request) {
    return ApiResponse.ok(kitchenService.joinById(RequestUtil.clientId(request), id));
  }

  @PutMapping("/{id}")
  public ApiResponse rename(@PathVariable String id, @RequestBody Map<String, String> body,
      HttpServletRequest request) {
    return ApiResponse.ok(kitchenService.rename(id, RequestUtil.clientId(request), body.get("name")));
  }

  @DeleteMapping("/{id}")
  public ApiResponse dissolve(@PathVariable String id, HttpServletRequest request) {
    kitchenService.dissolve(id, RequestUtil.clientId(request));
    return ApiResponse.ok(true);
  }

  @PostMapping("/{id}/leave")
  public ApiResponse leave(@PathVariable String id, HttpServletRequest request) {
    kitchenService.leave(id, RequestUtil.clientId(request));
    return ApiResponse.ok(true);
  }

  @GetMapping("/{id}/members")
  public ApiResponse members(@PathVariable String id, HttpServletRequest request) {
    return ApiResponse.ok(kitchenService.listMembers(id, RequestUtil.clientId(request)));
  }

  @PutMapping("/{id}/members/{openid}/balance")
  public ApiResponse updateBalance(@PathVariable String id, @PathVariable String openid,
      @RequestBody Map<String, Object> body, HttpServletRequest request) {
    BigDecimal balance = new BigDecimal(String.valueOf(body.get("balance")));
    return ApiResponse.ok(
        kitchenService.updateMemberBalance(id, RequestUtil.clientId(request), openid, balance));
  }

  @PutMapping("/{id}/members/{openid}/nickname")
  public ApiResponse updateNickname(@PathVariable String id, @PathVariable String openid,
      @RequestBody Map<String, String> body, HttpServletRequest request) {
    return ApiResponse.ok(
        kitchenService.updateMemberNickname(id, RequestUtil.clientId(request), openid, body.get("nickname")));
  }

  @PutMapping("/{id}/my-nickname")
  public ApiResponse updateMyNickname(@PathVariable String id, @RequestBody Map<String, String> body,
      HttpServletRequest request) {
    String openid = RequestUtil.clientId(request);
    return ApiResponse.ok(kitchenService.updateMemberNickname(id, openid, openid, body.get("nickname")));
  }

  @GetMapping("/{id}/my-balance")
  public ApiResponse myBalance(@PathVariable String id, HttpServletRequest request) {
    KitchenMember member = kitchenService.requireMember(id, RequestUtil.clientId(request));
    return ApiResponse.ok(member);
  }
}
