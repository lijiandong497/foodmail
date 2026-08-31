package com.tencent.wxcloudrun.controller;

import com.tencent.wxcloudrun.config.ApiResponse;
import com.tencent.wxcloudrun.model.CartItem;
import com.tencent.wxcloudrun.service.CartService;
import com.tencent.wxcloudrun.util.RequestUtil;
import com.tencent.wxcloudrun.util.UrlUtil;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {
  private final CartService cartService;

  public CartController(CartService cartService) {
    this.cartService = cartService;
  }

  private List<CartItem> withImageUrl(HttpServletRequest request, List<CartItem> items) {
    items.forEach(item -> UrlUtil.attachImageUrl(request, item.getFood()));
    return items;
  }

  @GetMapping
  public ApiResponse list(HttpServletRequest request) {
    String kitchenId = RequestUtil.kitchenId(request);
    String clientId = RequestUtil.clientId(request);
    return ApiResponse.ok(withImageUrl(request, cartService.list(kitchenId, clientId)));
  }

  @PostMapping
  public ApiResponse add(@RequestBody Map<String, Object> body, HttpServletRequest request) {
    String kitchenId = RequestUtil.kitchenId(request);
    String clientId = RequestUtil.clientId(request);
    String foodId = String.valueOf(body.get("foodId"));
    int quantity = body.get("quantity") == null ? 1 : ((Number) body.get("quantity")).intValue();
    return ApiResponse.ok(withImageUrl(request, cartService.add(kitchenId, clientId, foodId, quantity)));
  }

  @PutMapping("/{foodId}")
  public ApiResponse setQuantity(@PathVariable String foodId, @RequestBody Map<String, Object> body,
      HttpServletRequest request) {
    String kitchenId = RequestUtil.kitchenId(request);
    String clientId = RequestUtil.clientId(request);
    int quantity = ((Number) body.get("quantity")).intValue();
    return ApiResponse.ok(withImageUrl(request, cartService.setQuantity(kitchenId, clientId, foodId, quantity)));
  }

  @DeleteMapping("/{foodId}")
  public ApiResponse remove(@PathVariable String foodId, HttpServletRequest request) {
    String kitchenId = RequestUtil.kitchenId(request);
    String clientId = RequestUtil.clientId(request);
    return ApiResponse.ok(withImageUrl(request, cartService.remove(kitchenId, clientId, foodId)));
  }

  @DeleteMapping
  public ApiResponse clear(HttpServletRequest request) {
    String kitchenId = RequestUtil.kitchenId(request);
    String clientId = RequestUtil.clientId(request);
    return ApiResponse.ok(withImageUrl(request, cartService.clear(kitchenId, clientId)));
  }
}
