package com.tencent.wxcloudrun.controller;

import com.tencent.wxcloudrun.config.ApiResponse;
import com.tencent.wxcloudrun.service.FoodGroupService;
import com.tencent.wxcloudrun.util.RequestUtil;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/api/groups")
public class GroupController {
  private final FoodGroupService foodGroupService;

  public GroupController(FoodGroupService foodGroupService) {
    this.foodGroupService = foodGroupService;
  }

  @GetMapping
  public ApiResponse list(HttpServletRequest request) {
    String kitchenId = RequestUtil.kitchenId(request);
    return ApiResponse.ok(foodGroupService.list(kitchenId, RequestUtil.clientId(request)));
  }

  @PostMapping
  public ApiResponse create(@RequestBody Map<String, String> body, HttpServletRequest request) {
    String kitchenId = RequestUtil.kitchenId(request);
    return ApiResponse.ok(foodGroupService.create(kitchenId, RequestUtil.clientId(request), body.get("name")));
  }

  @PutMapping("/{id}")
  public ApiResponse rename(@PathVariable String id, @RequestBody Map<String, String> body, HttpServletRequest request) {
    String kitchenId = RequestUtil.kitchenId(request);
    return ApiResponse.ok(
        foodGroupService.rename(kitchenId, RequestUtil.clientId(request), id, body.get("name")));
  }

  @DeleteMapping("/{id}")
  public ApiResponse delete(@PathVariable String id, HttpServletRequest request) {
    String kitchenId = RequestUtil.kitchenId(request);
    foodGroupService.delete(kitchenId, RequestUtil.clientId(request), id);
    return ApiResponse.ok(true);
  }
}
