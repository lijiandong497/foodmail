package com.tencent.wxcloudrun.controller;

import com.tencent.wxcloudrun.config.ApiResponse;
import com.tencent.wxcloudrun.model.Food;
import com.tencent.wxcloudrun.service.FoodService;
import com.tencent.wxcloudrun.util.UrlUtil;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/foods")
public class FoodController {
  private final FoodService foodService;

  public FoodController(FoodService foodService) {
    this.foodService = foodService;
  }

  @GetMapping
  public ApiResponse list(@RequestParam(required = false) String groupId, HttpServletRequest request) {
    List<Food> foods = foodService.list(groupId).stream()
        .peek(f -> UrlUtil.attachImageUrl(request, f))
        .collect(Collectors.toList());
    return ApiResponse.ok(foods);
  }

  @GetMapping("/{id}")
  public ApiResponse get(@PathVariable String id, HttpServletRequest request) {
    Food food = foodService.get(id);
    UrlUtil.attachImageUrl(request, food);
    return ApiResponse.ok(food);
  }

  @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ApiResponse create(@RequestParam String name,
      @RequestParam String groupId,
      @RequestParam BigDecimal price,
      @RequestParam(required = false, defaultValue = "") String description,
      @RequestParam("image") MultipartFile image,
      HttpServletRequest request) throws Exception {
    Food food = foodService.create(name, groupId, price, description, image);
    UrlUtil.attachImageUrl(request, food);
    return ApiResponse.ok(food);
  }

  @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
  public ApiResponse createJson(@RequestBody Map<String, Object> body, HttpServletRequest request) throws Exception {
    String name = String.valueOf(body.get("name"));
    String groupId = String.valueOf(body.get("groupId"));
    BigDecimal price = new BigDecimal(String.valueOf(body.get("price")));
    String description = body.get("description") == null ? "" : String.valueOf(body.get("description"));
    String imageBase64 = body.get("imageBase64") == null ? "" : String.valueOf(body.get("imageBase64"));
    String imageExt = body.get("imageExt") == null ? ".jpg" : String.valueOf(body.get("imageExt"));
    Food food = foodService.createFromBase64(name, groupId, price, description, imageBase64, imageExt);
    UrlUtil.attachImageUrl(request, food);
    return ApiResponse.ok(food);
  }

  @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
  public ApiResponse updateJson(@PathVariable String id, @RequestBody Map<String, Object> body,
      HttpServletRequest request) throws Exception {
    String name = body.get("name") == null ? null : String.valueOf(body.get("name"));
    String groupId = body.get("groupId") == null ? null : String.valueOf(body.get("groupId"));
    BigDecimal price = body.get("price") == null ? null : new BigDecimal(String.valueOf(body.get("price")));
    String description = body.get("description") == null ? null : String.valueOf(body.get("description"));
    String imageBase64 = body.get("imageBase64") == null ? null : String.valueOf(body.get("imageBase64"));
    String imageExt = body.get("imageExt") == null ? ".jpg" : String.valueOf(body.get("imageExt"));
    Food food;
    if (imageBase64 != null && !imageBase64.trim().isEmpty()) {
      food = foodService.updateFromBase64(id, name, groupId, price, description, imageBase64, imageExt);
    } else {
      food = foodService.update(id, name, groupId, price, description, null);
    }
    UrlUtil.attachImageUrl(request, food);
    return ApiResponse.ok(food);
  }

  @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ApiResponse updateMultipart(@PathVariable String id,
      @RequestParam(required = false) String name,
      @RequestParam(required = false) String groupId,
      @RequestParam(required = false) BigDecimal price,
      @RequestParam(required = false) String description,
      @RequestParam(value = "image", required = false) MultipartFile image,
      HttpServletRequest request) throws Exception {
    Food food = foodService.update(id, name, groupId, price, description, image);
    UrlUtil.attachImageUrl(request, food);
    return ApiResponse.ok(food);
  }

  @DeleteMapping("/{id}")
  public ApiResponse delete(@PathVariable String id) {
    foodService.delete(id);
    return ApiResponse.ok(true);
  }
}
