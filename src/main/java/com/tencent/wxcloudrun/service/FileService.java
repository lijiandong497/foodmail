package com.tencent.wxcloudrun.service;

import com.tencent.wxcloudrun.config.BusinessException;
import com.tencent.wxcloudrun.dao.FileMapper;
import com.tencent.wxcloudrun.model.StoredFile;
import com.tencent.wxcloudrun.util.IdUtil;
import org.springframework.stereotype.Service;

@Service
public class FileService {
  private final FileMapper fileMapper;

  public FileService(FileMapper fileMapper) {
    this.fileMapper = fileMapper;
  }

  public StoredFile get(String id) {
    StoredFile file = fileMapper.findById(id);
    if (file == null || file.getData() == null || file.getData().length == 0) {
      throw new BusinessException(404, "文件不存在");
    }
    return file;
  }

  public String save(byte[] data, String contentType) {
    if (data == null || data.length == 0) {
      throw new BusinessException(400, "文件内容为空");
    }
    StoredFile file = new StoredFile();
    file.setId(IdUtil.uid("img"));
    file.setContentType(contentType == null || contentType.isEmpty() ? "image/jpeg" : contentType);
    file.setData(data);
    file.setCreatedAt(System.currentTimeMillis());
    fileMapper.insert(file);
    return file.getId();
  }

  /** 校验并规范化对象存储 fileID（cloud://...）。 */
  public String requireCloudImageRef(String imageRef) {
    if (imageRef == null || imageRef.trim().isEmpty()) {
      throw new BusinessException(400, "请上传图片");
    }
    String ref = imageRef.trim();
    if (ref.startsWith("cloud://")) {
      if (ref.length() > 512) {
        throw new BusinessException(400, "图片引用无效");
      }
      return ref;
    }
    throw new BusinessException(400, "图片引用无效，请重新上传");
  }

  public static boolean isDbFile(String imageRef) {
    return imageRef != null && imageRef.startsWith("img-");
  }

  public void deleteIfExists(String id) {
    if (!isDbFile(id)) {
      return;
    }
    fileMapper.deleteById(id);
  }

  public static String contentTypeFromExt(String imageExt) {
    if (imageExt == null) {
      return "image/jpeg";
    }
    String ext = imageExt.trim().toLowerCase();
    if (!ext.startsWith(".")) {
      ext = "." + ext;
    }
    switch (ext) {
      case ".png":
        return "image/png";
      case ".gif":
        return "image/gif";
      case ".webp":
        return "image/webp";
      case ".jpeg":
      case ".jpg":
      default:
        return "image/jpeg";
    }
  }
}
