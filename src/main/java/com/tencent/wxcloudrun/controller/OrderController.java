package com.tencent.wxcloudrun.controller;

import com.tencent.wxcloudrun.config.ApiResponse;
import com.tencent.wxcloudrun.model.Order;
import com.tencent.wxcloudrun.service.OrderService;
import com.tencent.wxcloudrun.util.RequestUtil;
import com.tencent.wxcloudrun.util.UrlUtil;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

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
}
