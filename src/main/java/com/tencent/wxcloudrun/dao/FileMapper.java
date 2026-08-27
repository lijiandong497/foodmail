package com.tencent.wxcloudrun.dao;

import com.tencent.wxcloudrun.model.StoredFile;
import org.apache.ibatis.annotations.Param;

public interface FileMapper {
  StoredFile findById(@Param("id") String id);

  int insert(StoredFile file);

  int deleteById(@Param("id") String id);
}
