package com.tencent.wxcloudrun.service;

import com.tencent.wxcloudrun.config.BusinessException;
import com.tencent.wxcloudrun.dao.CartMapper;
import com.tencent.wxcloudrun.dao.OrderMapper;
import com.tencent.wxcloudrun.model.CartItem;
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
    kitchenService.requireMember(kitchenId, clientId);
    List<Order> orders = orderMapper.findByKitchenAndClient(kitchenId, clientId);
    for (Order order : orders) {
      order.setItems(orderMapper.findItemsByOrderId(order.getId()));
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
    order.setStatus("confirmed");
    orderMapper.insertOrder(order);
    for (OrderItem item : items) {
      item.setOrderId(order.getId());
      orderMapper.insertOrderItem(item);
    }
    cartMapper.clearByKitchenAndClient(kitchenId, clientId);
    return order;
  }
}
