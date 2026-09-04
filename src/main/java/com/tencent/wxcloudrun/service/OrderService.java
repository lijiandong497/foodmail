package com.tencent.wxcloudrun.service;

import com.tencent.wxcloudrun.config.BusinessException;
import com.tencent.wxcloudrun.dao.CartMapper;
import com.tencent.wxcloudrun.dao.OrderMapper;
import com.tencent.wxcloudrun.model.CartItem;
import com.tencent.wxcloudrun.model.KitchenMember;
import com.tencent.wxcloudrun.model.Order;
import com.tencent.wxcloudrun.model.OrderItem;
import com.tencent.wxcloudrun.util.IdUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {
  public static final String STATUS_OPEN = "open";
  public static final String STATUS_COMPLETED = "completed";

  private final OrderMapper orderMapper;
  private final CartService cartService;
  private final CartMapper cartMapper;
  private final KitchenService kitchenService;

  public OrderService(OrderMapper orderMapper, CartService cartService, CartMapper cartMapper,
      KitchenService kitchenService) {
    this.orderMapper = orderMapper;
    this.cartService = cartService;
    this.cartMapper = cartMapper;
    this.kitchenService = kitchenService;
  }

  public List<Order> list(String kitchenId, String clientId) {
    KitchenMember member = kitchenService.requireMember(kitchenId, clientId);
    List<Order> orders;
    if ("owner".equals(member.getRole())) {
      orders = orderMapper.findByKitchenId(kitchenId);
    } else {
      orders = orderMapper.findByKitchenAndClient(kitchenId, clientId);
    }
    for (Order order : orders) {
      order.setItems(orderMapper.findItemsByOrderId(order.getId()));
      normalizeStatus(order);
    }
    return orders;
  }

  @Transactional
  public Order create(String kitchenId, String clientId) {
    kitchenService.requireMember(kitchenId, clientId);
    List<CartItem> cart = cartService.list(kitchenId, clientId);
    if (cart.isEmpty()) {
      throw new BusinessException(400, "购物车为空");
    }
    List<OrderItem> items = new ArrayList<>();
    BigDecimal total = BigDecimal.ZERO;
    for (CartItem line : cart) {
      OrderItem item = new OrderItem();
      item.setFoodId(line.getFoodId());
      item.setName(line.getFood().getName());
      item.setImage(line.getFood().getImage());
      item.setPrice(line.getFood().getPrice());
      item.setQuantity(line.getQuantity());
      items.add(item);
      total = total.add(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
    }
    kitchenService.deductBalance(kitchenId, clientId, total);

    Order order = new Order();
    order.setId(IdUtil.uid("o"));
    order.setKitchenId(kitchenId);
    order.setClientId(clientId);
    order.setItems(items);
    order.setTotal(total);
    order.setCreatedAt(System.currentTimeMillis());
    order.setStatus(STATUS_OPEN);
    orderMapper.insertOrder(order);
    for (OrderItem item : items) {
      item.setOrderId(order.getId());
      orderMapper.insertOrderItem(item);
    }
    cartMapper.clearByKitchenAndClient(kitchenId, clientId);
    return order;
  }

  @Transactional
  public Order updateStatus(String kitchenId, String operatorOpenid, String orderId, String status) {
    kitchenService.requireOwner(kitchenId, operatorOpenid);
    String next = normalizeIncomingStatus(status);
    Order order = orderMapper.findById(orderId);
    if (order == null || !kitchenId.equals(order.getKitchenId())) {
      throw new BusinessException(404, "订单不存在");
    }
    orderMapper.updateStatus(orderId, kitchenId, next);
    order.setStatus(next);
    order.setItems(orderMapper.findItemsByOrderId(orderId));
    return order;
  }

  private void normalizeStatus(Order order) {
    if (order == null || order.getStatus() == null) {
      return;
    }
    String status = order.getStatus();
    if (STATUS_COMPLETED.equals(status)) {
      return;
    }
    // 历史状态统一视为未完成
    if ("paid".equals(status) || "confirmed".equals(status) || "pending".equals(status)) {
      order.setStatus(STATUS_OPEN);
    }
  }

  private String normalizeIncomingStatus(String status) {
    if (status == null || status.trim().isEmpty()) {
      throw new BusinessException(400, "缺少订单状态");
    }
    String value = status.trim().toLowerCase();
    if (STATUS_COMPLETED.equals(value) || "done".equals(value) || "已完成".equals(status.trim())) {
      return STATUS_COMPLETED;
    }
    if (STATUS_OPEN.equals(value) || "unfinished".equals(value) || "未完成".equals(status.trim())) {
      return STATUS_OPEN;
    }
    throw new BusinessException(400, "状态仅支持：已完成 / 未完成");
  }
}
