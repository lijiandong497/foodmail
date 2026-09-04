package com.tencent.wxcloudrun.dao;

import com.tencent.wxcloudrun.model.Order;
import com.tencent.wxcloudrun.model.OrderItem;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface OrderMapper {
  List<Order> findByKitchenAndClient(@Param("kitchenId") String kitchenId, @Param("clientId") String clientId);

  List<Order> findByKitchenId(@Param("kitchenId") String kitchenId);

  Order findById(@Param("id") String id);

  List<OrderItem> findItemsByOrderId(@Param("orderId") String orderId);

  int insertOrder(Order order);

  int insertOrderItem(OrderItem item);

  int updateStatus(@Param("id") String id, @Param("kitchenId") String kitchenId, @Param("status") String status);

  int deleteByKitchenId(@Param("kitchenId") String kitchenId);

  int deleteItemsByKitchenId(@Param("kitchenId") String kitchenId);
}
