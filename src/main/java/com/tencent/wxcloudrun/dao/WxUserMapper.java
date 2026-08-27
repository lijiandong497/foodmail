package com.tencent.wxcloudrun.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface WxUserMapper {
  int upsert(@Param("openid") String openid, @Param("sessionKey") String sessionKey, @Param("updatedAt") long updatedAt);
}
