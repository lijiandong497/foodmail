package com.tencent.wxcloudrun.dao;

import com.tencent.wxcloudrun.model.Moment;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface MomentMapper {
  List<Moment> findAll(@Param("limit") int limit, @Param("offset") int offset);

  Moment findById(@Param("id") String id);

  int insert(Moment moment);

  int deleteById(@Param("id") String id);
}
