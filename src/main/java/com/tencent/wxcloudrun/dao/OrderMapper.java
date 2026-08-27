package com.tencent.wxcloudrun.dao;

import com.tencent.wxcloudrun.model.Order;
import com.tencent.wxcloudrun.model.OrderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OrderMapper {
  List<Order> findByClientId(@Param("clientId") String clientId);

  List<OrderItem> findItemsByOrderId(@Param("orderId") String orderId);

  int insertOrder(Order order);

  int insertOrderItem(OrderItem item);
}
