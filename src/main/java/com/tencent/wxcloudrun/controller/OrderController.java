package com.tencent.wxcloudrun.controller;

import com.tencent.wxcloudrun.config.ApiResponse;
import com.tencent.wxcloudrun.model.Order;
import com.tencent.wxcloudrun.service.OrderService;
import com.tencent.wxcloudrun.util.RequestUtil;
import com.tencent.wxcloudrun.util.UrlUtil;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
  private final OrderService orderService;

  public OrderController(OrderService orderService) {
    this.orderService = orderService;
  }

  @GetMapping
  public ApiResponse list(HttpServletRequest request) {
    String kitchenId = RequestUtil.kitchenId(request);
    String clientId = RequestUtil.clientId(request);
    List<Order> orders = orderService.list(kitchenId, clientId);
    orders.forEach(order -> order.getItems().forEach(item -> UrlUtil.attachImageUrl(request, item)));
    return ApiResponse.ok(orders);
  }

  @PostMapping
  public ApiResponse create(HttpServletRequest request) {
    String kitchenId = RequestUtil.kitchenId(request);
    String clientId = RequestUtil.clientId(request);
    Order order = orderService.create(kitchenId, clientId);
    order.getItems().forEach(item -> UrlUtil.attachImageUrl(request, item));
    return ApiResponse.ok(order);
  }

  @PutMapping("/{id}/status")
  public ApiResponse updateStatus(@PathVariable String id, @RequestBody Map<String, Object> body,
      HttpServletRequest request) {
    String kitchenId = RequestUtil.kitchenId(request);
    String clientId = RequestUtil.clientId(request);
    String status = body.get("status") == null ? "" : String.valueOf(body.get("status"));
    Order order = orderService.updateStatus(kitchenId, clientId, id, status);
    order.getItems().forEach(item -> UrlUtil.attachImageUrl(request, item));
    return ApiResponse.ok(order);
  }
}
