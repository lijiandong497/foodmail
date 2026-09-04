package com.tencent.wxcloudrun.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tencent.wxcloudrun.config.BusinessException;
import com.tencent.wxcloudrun.dao.MomentMapper;
import com.tencent.wxcloudrun.model.Moment;
import com.tencent.wxcloudrun.util.IdUtil;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;

@Service
public class MomentService {
  private static final int MAX_CAPTION = 500;
  private static final int MAX_IMAGES = 9;
  private static final int DEFAULT_LIMIT = 50;
  private static final int MAX_LIMIT = 100;
  private static final ObjectMapper MAPPER = new ObjectMapper();

  private final MomentMapper momentMapper;
  private final FileService fileService;

  public MomentService(MomentMapper momentMapper, FileService fileService) {
    this.momentMapper = momentMapper;
    this.fileService = fileService;
  }

  public List<Moment> list(String viewerOpenid, Integer limit, Integer offset) {
    int lim = limit == null ? DEFAULT_LIMIT : Math.min(Math.max(limit, 1), MAX_LIMIT);
    int off = offset == null ? 0 : Math.max(offset, 0);
    List<Moment> moments = momentMapper.findAll(lim, off);
    for (Moment moment : moments) {
      hydrateImages(moment);
      moment.setMine(viewerOpenid != null && viewerOpenid.equals(moment.getOpenid()));
    }
    return moments;
  }

  public Moment create(String openid, String nickname, String caption, MultipartFile image) throws IOException {
    validateCaption(caption);
    if (image == null || image.isEmpty()) {
      throw new BusinessException(400, "请上传饭菜照片");
    }
    return insert(openid, nickname, caption, Collections.singletonList(saveImage(image)));
  }

  public Moment createFromCloudImages(String openid, String nickname, String caption, List<String> cloudImageRefs) {
    validateCaption(caption);
    List<String> images = normalizeCloudImages(cloudImageRefs);
    return insert(openid, nickname, caption, images);
  }

  public Moment createFromCloudImage(String openid, String nickname, String caption, String cloudImageRef) {
    return createFromCloudImages(openid, nickname, caption, Collections.singletonList(cloudImageRef));
  }

  public Moment createFromBytes(String openid, String nickname, String caption, byte[] imageBytes, String imageExt) {
    validateCaption(caption);
    if (imageBytes == null || imageBytes.length == 0) {
      throw new BusinessException(400, "请上传饭菜照片");
    }
    String imageId = fileService.save(imageBytes, FileService.contentTypeFromExt(normalizeImageExt(imageExt)));
    return insert(openid, nickname, caption, Collections.singletonList(imageId));
  }

  public Moment createFromBase64(String openid, String nickname, String caption, String imageBase64, String imageExt) {
    return createFromBytes(openid, nickname, caption, decodeImageBase64(imageBase64), imageExt);
  }

  public void delete(String openid, String id) {
    Moment moment = momentMapper.findById(id);
    if (moment == null) {
      throw new BusinessException(404, "动态不存在");
    }
    if (!openid.equals(moment.getOpenid())) {
      throw new BusinessException(403, "只能删除自己的动态");
    }
    hydrateImages(moment);
    momentMapper.deleteById(id);
    for (String ref : moment.getImages()) {
      fileService.deleteIfExists(ref);
    }
  }

  public List<String> parseImageRefs(String raw) {
    if (raw == null || raw.trim().isEmpty()) {
      return new ArrayList<>();
    }
    String value = raw.trim();
    if (value.startsWith("[")) {
      try {
        List<String> list = MAPPER.readValue(value, new TypeReference<List<String>>() {});
        List<String> result = new ArrayList<>();
        if (list != null) {
          for (String item : list) {
            if (item != null && !item.trim().isEmpty()) {
              result.add(item.trim());
            }
          }
        }
        return result;
      } catch (Exception ignored) {
        // fall through
      }
    }
    return new ArrayList<>(Collections.singletonList(value));
  }

  public String serializeImages(List<String> images) {
    if (images == null || images.isEmpty()) {
      throw new BusinessException(400, "请上传饭菜照片");
    }
    if (images.size() == 1) {
      return images.get(0);
    }
    try {
      return MAPPER.writeValueAsString(images);
    } catch (Exception ex) {
      throw new BusinessException(500, "保存图片失败");
    }
  }

  private void hydrateImages(Moment moment) {
    List<String> images = parseImageRefs(moment.getImage());
    moment.setImages(images);
  }

  private List<String> normalizeCloudImages(List<String> cloudImageRefs) {
    if (cloudImageRefs == null || cloudImageRefs.isEmpty()) {
      throw new BusinessException(400, "请上传饭菜照片");
    }
    if (cloudImageRefs.size() > MAX_IMAGES) {
      throw new BusinessException(400, "最多上传" + MAX_IMAGES + "张图片");
    }
    List<String> images = new ArrayList<>();
    for (String ref : cloudImageRefs) {
      images.add(fileService.requireCloudImageRef(ref));
    }
    return images;
  }

  private Moment insert(String openid, String nickname, String caption, List<String> images) {
    if (openid == null || openid.trim().isEmpty() || "anonymous".equals(openid)) {
      throw new BusinessException(401, "请先登录");
    }
    if (images == null || images.isEmpty()) {
      throw new BusinessException(400, "请上传饭菜照片");
    }
    Moment moment = new Moment();
    moment.setId(IdUtil.uid("m"));
    moment.setOpenid(openid.trim());
    moment.setNickname(normalizeNickname(nickname, openid));
    moment.setCaption(caption == null ? "" : caption.trim());
    moment.setImages(images);
    moment.setImage(serializeImages(images));
    moment.setCreatedAt(System.currentTimeMillis());
    moment.setMine(true);
    momentMapper.insert(moment);
    return moment;
  }

  private void validateCaption(String caption) {
    if (caption != null && caption.trim().length() > MAX_CAPTION) {
      throw new BusinessException(400, "文字不能超过" + MAX_CAPTION + "字");
    }
  }

  private String normalizeNickname(String nickname, String openid) {
    if (nickname != null && !nickname.trim().isEmpty()) {
      String name = nickname.trim();
      return name.length() > 32 ? name.substring(0, 32) : name;
    }
    if (openid != null && openid.length() >= 4) {
      return "食客" + openid.substring(openid.length() - 4);
    }
    return "食客";
  }

  private String saveImage(MultipartFile image) throws IOException {
    String original = image.getOriginalFilename();
    String ext = ".jpg";
    if (original != null && original.contains(".")) {
      ext = original.substring(original.lastIndexOf('.'));
    }
    return fileService.save(image.getBytes(), FileService.contentTypeFromExt(normalizeImageExt(ext)));
  }

  private byte[] decodeImageBase64(String imageBase64) {
    if (imageBase64 == null || imageBase64.trim().isEmpty()) {
      throw new BusinessException(400, "请上传饭菜照片");
    }
    String value = imageBase64.trim();
    int commaIndex = value.indexOf(',');
    if (value.startsWith("data:") && commaIndex > 0) {
      value = value.substring(commaIndex + 1);
    }
    try {
      return Base64.getDecoder().decode(value);
    } catch (IllegalArgumentException ex) {
      throw new BusinessException(400, "图片数据无效");
    }
  }

  private String normalizeImageExt(String imageExt) {
    if (imageExt == null || imageExt.trim().isEmpty()) {
      return ".jpg";
    }
    String ext = imageExt.trim().toLowerCase();
    if (!ext.startsWith(".")) {
      ext = "." + ext;
    }
    if (!ext.matches("\\.(jpg|jpeg|png|gif|webp)")) {
      return ".jpg";
    }
    return ext;
  }
}
