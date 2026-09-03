package com.tencent.wxcloudrun.dao;

import com.tencent.wxcloudrun.model.KitchenMember;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

public interface KitchenMemberMapper {
  KitchenMember findByKitchenAndOpenid(@Param("kitchenId") String kitchenId, @Param("openid") String openid);

  List<KitchenMember> findByKitchenId(@Param("kitchenId") String kitchenId);

  int insert(KitchenMember member);

  int updateBalance(@Param("kitchenId") String kitchenId, @Param("openid") String openid,
      @Param("balance") BigDecimal balance);

  int updateNickname(@Param("kitchenId") String kitchenId, @Param("openid") String openid,
      @Param("nickname") String nickname);

  int deductBalance(@Param("kitchenId") String kitchenId, @Param("openid") String openid,
      @Param("amount") BigDecimal amount);

  int deleteByKitchenAndOpenid(@Param("kitchenId") String kitchenId, @Param("openid") String openid);

  int deleteByKitchenId(@Param("kitchenId") String kitchenId);

  int countByKitchenId(@Param("kitchenId") String kitchenId);
}
