package com.tencent.wxcloudrun.controller;

import com.tencent.wxcloudrun.config.ApiResponse;
import com.tencent.wxcloudrun.service.FoodGroupService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/groups")
public class GroupController {
  private final FoodGroupService foodGroupService;

  public GroupController(FoodGroupService foodGroupService) {
    this.foodGroupService = foodGroupService;
  }

  @GetMapping
  public ApiResponse list() {
    return ApiResponse.ok(foodGroupService.list());
  }

  @PostMapping
  public ApiResponse create(@RequestBody Map<String, String> body) {
    return ApiResponse.ok(foodGroupService.create(body.get("name")));
  }

  @PutMapping("/{id}")
  public ApiResponse rename(@PathVariable String id, @RequestBody Map<String, String> body) {
    return ApiResponse.ok(foodGroupService.rename(id, body.get("name")));
  }

  @DeleteMapping("/{id}")
  public ApiResponse delete(@PathVariable String id) {
    foodGroupService.delete(id);
    return ApiResponse.ok(true);
  }
}
