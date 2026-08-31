package com.tencent.wxcloudrun.dao;

import com.tencent.wxcloudrun.model.Kitchen;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface KitchenMapper {
  Kitchen findById(@Param("id") String id);

  Kitchen findByInviteCode(@Param("inviteCode") String inviteCode);

  List<Kitchen> findByOpenid(@Param("openid") String openid);

  int insert(Kitchen kitchen);

  int updateName(@Param("id") String id, @Param("name") String name);

  int deleteById(@Param("id") String id);
}
