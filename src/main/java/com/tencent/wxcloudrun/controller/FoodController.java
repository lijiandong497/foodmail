package com.tencent.wxcloudrun.controller;

import com.tencent.wxcloudrun.config.ApiResponse;
import com.tencent.wxcloudrun.model.Food;
import com.tencent.wxcloudrun.service.FoodService;
import com.tencent.wxcloudrun.util.RequestUtil;
import com.tencent.wxcloudrun.util.UrlUtil;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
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
    String kitchenId = RequestUtil.kitchenId(request);
    String openid = RequestUtil.clientId(request);
    List<Food> foods = foodService.list(kitchenId, openid, groupId).stream()
        .peek(f -> UrlUtil.attachImageUrl(request, f))
        .collect(Collectors.toList());
    return ApiResponse.ok(foods);
  }

  @GetMapping("/{id}")
  public ApiResponse get(@PathVariable String id, HttpServletRequest request) {
    String kitchenId = RequestUtil.kitchenId(request);
    String openid = RequestUtil.clientId(request);
    Food food = foodService.get(kitchenId, openid, id);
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
    String kitchenId = RequestUtil.kitchenId(request);
    String openid = RequestUtil.clientId(request);
    Food food = foodService.create(kitchenId, openid, name, groupId, price, description, image);
    UrlUtil.attachImageUrl(request, food);
    return ApiResponse.ok(food);
  }

  @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
  public ApiResponse createJson(@RequestBody Map<String, Object> body, HttpServletRequest request) throws Exception {
    String kitchenId = RequestUtil.kitchenId(request);
    String openid = RequestUtil.clientId(request);
    String name = String.valueOf(body.get("name"));
    String groupId = String.valueOf(body.get("groupId"));
    BigDecimal price = new BigDecimal(String.valueOf(body.get("price")));
    String description = body.get("description") == null ? "" : String.valueOf(body.get("description"));
    String image = body.get("image") == null ? "" : String.valueOf(body.get("image"));
    String imageBase64 = body.get("imageBase64") == null ? "" : String.valueOf(body.get("imageBase64"));
    String imageExt = body.get("imageExt") == null ? ".jpg" : String.valueOf(body.get("imageExt"));
    Food food;
    if (image != null && image.startsWith("cloud://")) {
      food = foodService.createFromCloudImage(kitchenId, openid, name, groupId, price, description, image);
    } else {
      food = foodService.createFromBase64(kitchenId, openid, name, groupId, price, description, imageBase64,
          imageExt);
    }
    UrlUtil.attachImageUrl(request, food);
    return ApiResponse.ok(food);
  }

  @PostMapping(value = "/upload-binary", consumes = MediaType.APPLICATION_OCTET_STREAM_VALUE)
  public ApiResponse createBinary(@RequestHeader("X-Food-Name") String name,
      @RequestHeader("X-Food-Group-Id") String groupId,
      @RequestHeader("X-Food-Price") String price,
      @RequestHeader(value = "X-Food-Description", required = false, defaultValue = "") String description,
      @RequestHeader(value = "X-Image-Ext", required = false, defaultValue = ".jpg") String imageExt,
      @RequestBody byte[] imageBytes,
      HttpServletRequest request) throws Exception {
    String kitchenId = RequestUtil.kitchenId(request);
    String openid = RequestUtil.clientId(request);
    Food food = foodService.createFromBytes(
        kitchenId,
        openid,
        decodeHeader(name),
        groupId,
        new BigDecimal(price),
        decodeHeader(description),
        imageBytes,
        imageExt);
    UrlUtil.attachImageUrl(request, food);
    return ApiResponse.ok(food);
  }

  @PutMapping(value = "/{id}/upload-binary", consumes = MediaType.APPLICATION_OCTET_STREAM_VALUE)
  public ApiResponse updateBinary(@PathVariable String id,
      @RequestHeader(value = "X-Food-Name", required = false) String name,
      @RequestHeader(value = "X-Food-Group-Id", required = false) String groupId,
      @RequestHeader(value = "X-Food-Price", required = false) String price,
      @RequestHeader(value = "X-Food-Description", required = false) String description,
      @RequestHeader(value = "X-Image-Ext", required = false, defaultValue = ".jpg") String imageExt,
      @RequestBody byte[] imageBytes,
      HttpServletRequest request) throws Exception {
    String kitchenId = RequestUtil.kitchenId(request);
    String openid = RequestUtil.clientId(request);
    Food food = foodService.updateFromBytes(
        kitchenId,
        openid,
        id,
        name == null ? null : decodeHeader(name),
        groupId,
        price == null ? null : new BigDecimal(price),
        description == null ? null : decodeHeader(description),
        imageBytes,
        imageExt);
    UrlUtil.attachImageUrl(request, food);
    return ApiResponse.ok(food);
  }

  @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
  public ApiResponse updateJson(@PathVariable String id, @RequestBody Map<String, Object> body,
      HttpServletRequest request) throws Exception {
    String kitchenId = RequestUtil.kitchenId(request);
    String openid = RequestUtil.clientId(request);
    String name = body.get("name") == null ? null : String.valueOf(body.get("name"));
    String groupId = body.get("groupId") == null ? null : String.valueOf(body.get("groupId"));
    BigDecimal price = body.get("price") == null ? null : new BigDecimal(String.valueOf(body.get("price")));
    String description = body.get("description") == null ? null : String.valueOf(body.get("description"));
    String image = body.get("image") == null ? null : String.valueOf(body.get("image"));
    String imageBase64 = body.get("imageBase64") == null ? null : String.valueOf(body.get("imageBase64"));
    String imageExt = body.get("imageExt") == null ? ".jpg" : String.valueOf(body.get("imageExt"));
    Food food;
    if (image != null && image.startsWith("cloud://")) {
      food = foodService.updateCloudImage(kitchenId, openid, id, name, groupId, price, description, image);
    } else if (imageBase64 != null && !imageBase64.trim().isEmpty()) {
      food = foodService.updateFromBase64(kitchenId, openid, id, name, groupId, price, description, imageBase64,
          imageExt);
    } else {
      food = foodService.update(kitchenId, openid, id, name, groupId, price, description, null);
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
    String kitchenId = RequestUtil.kitchenId(request);
    String openid = RequestUtil.clientId(request);
    Food food = foodService.update(kitchenId, openid, id, name, groupId, price, description, image);
    UrlUtil.attachImageUrl(request, food);
    return ApiResponse.ok(food);
  }

  @DeleteMapping("/{id}")
  public ApiResponse delete(@PathVariable String id, HttpServletRequest request) {
    String kitchenId = RequestUtil.kitchenId(request);
    String openid = RequestUtil.clientId(request);
    foodService.delete(kitchenId, openid, id);
    return ApiResponse.ok(true);
  }

  private String decodeHeader(String value) {
    if (value == null) {
      return null;
    }
    try {
      return URLDecoder.decode(value, StandardCharsets.UTF_8.name());
    } catch (Exception ex) {
      return value;
    }
  }
}
