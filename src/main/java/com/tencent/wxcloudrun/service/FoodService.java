package com.tencent.wxcloudrun.service;

import com.tencent.wxcloudrun.config.BusinessException;
import com.tencent.wxcloudrun.dao.CartMapper;
import com.tencent.wxcloudrun.dao.FoodMapper;
import com.tencent.wxcloudrun.model.Food;
import com.tencent.wxcloudrun.util.IdUtil;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Base64;
import java.util.List;

@Service
public class FoodService {
  private final FoodMapper foodMapper;
  private final FoodGroupService foodGroupService;
  private final CartMapper cartMapper;
  private final FileService fileService;
  private final KitchenService kitchenService;

  public FoodService(FoodMapper foodMapper, FoodGroupService foodGroupService, CartMapper cartMapper,
      FileService fileService, KitchenService kitchenService) {
    this.foodMapper = foodMapper;
    this.foodGroupService = foodGroupService;
    this.cartMapper = cartMapper;
    this.fileService = fileService;
    this.kitchenService = kitchenService;
  }

  public List<Food> list(String kitchenId, String openid, String groupId) {
    kitchenService.requireMember(kitchenId, openid);
    return foodMapper.findAllByKitchenId(kitchenId, groupId);
  }

  public Food get(String kitchenId, String openid, String id) {
    kitchenService.requireMember(kitchenId, openid);
    Food food = foodMapper.findByIdInKitchen(kitchenId, id);
    if (food == null) {
      throw new BusinessException(404, "食物不存在");
    }
    return food;
  }

  public Food create(String kitchenId, String openid, String name, String groupId, BigDecimal price,
      String description, MultipartFile image) throws IOException {
    kitchenService.requireOwner(kitchenId, openid);
    validateFoodInput(kitchenId, name, groupId, price, image, true);
    Food food = buildFood(kitchenId, name, groupId, price, description, saveImage(image));
    foodMapper.insert(food);
    return food;
  }

  public Food createFromCloudImage(String kitchenId, String openid, String name, String groupId, BigDecimal price,
      String description, String cloudImageRef) {
    kitchenService.requireOwner(kitchenId, openid);
    validateFoodInputBytes(kitchenId, name, groupId, price, new byte[0], false);
    String imageRef = fileService.requireCloudImageRef(cloudImageRef);
    Food food = buildFood(kitchenId, name, groupId, price, description, imageRef);
    foodMapper.insert(food);
    return food;
  }

  public Food createFromBase64(String kitchenId, String openid, String name, String groupId, BigDecimal price,
      String description, String imageBase64, String imageExt) throws IOException {
    return createFromBytes(kitchenId, openid, name, groupId, price, description,
        decodeImageBase64(imageBase64), imageExt);
  }

  public Food createFromBytes(String kitchenId, String openid, String name, String groupId, BigDecimal price,
      String description, byte[] imageBytes, String imageExt) throws IOException {
    kitchenService.requireOwner(kitchenId, openid);
    validateFoodInputBytes(kitchenId, name, groupId, price, imageBytes, true);
    Food food = buildFood(kitchenId, name, groupId, price, description, saveImageBytes(imageBytes, imageExt));
    foodMapper.insert(food);
    return food;
  }

  public Food update(String kitchenId, String openid, String id, String name, String groupId, BigDecimal price,
      String description, MultipartFile image) throws IOException {
    kitchenService.requireOwner(kitchenId, openid);
    Food food = get(kitchenId, openid, id);
    applyUpdates(kitchenId, food, name, groupId, price, description);
    if (image != null && !image.isEmpty()) {
      replaceImage(food, saveImage(image));
    }
    foodMapper.update(food);
    return food;
  }

  public Food updateCloudImage(String kitchenId, String openid, String id, String name, String groupId,
      BigDecimal price, String description, String cloudImageRef) {
    kitchenService.requireOwner(kitchenId, openid);
    Food food = get(kitchenId, openid, id);
    applyUpdates(kitchenId, food, name, groupId, price, description);
    if (cloudImageRef != null && !cloudImageRef.trim().isEmpty()) {
      replaceImage(food, fileService.requireCloudImageRef(cloudImageRef));
    }
    foodMapper.update(food);
    return food;
  }

  public Food updateFromBase64(String kitchenId, String openid, String id, String name, String groupId,
      BigDecimal price, String description, String imageBase64, String imageExt) throws IOException {
    return updateFromBytes(kitchenId, openid, id, name, groupId, price, description,
        decodeImageBase64(imageBase64), imageExt);
  }

  public Food updateFromBytes(String kitchenId, String openid, String id, String name, String groupId,
      BigDecimal price, String description, byte[] imageBytes, String imageExt) throws IOException {
    kitchenService.requireOwner(kitchenId, openid);
    Food food = get(kitchenId, openid, id);
    applyUpdates(kitchenId, food, name, groupId, price, description);
    if (imageBytes != null && imageBytes.length > 0) {
      replaceImage(food, saveImageBytes(imageBytes, imageExt));
    }
    foodMapper.update(food);
    return food;
  }

  public void delete(String kitchenId, String openid, String id) {
    kitchenService.requireOwner(kitchenId, openid);
    Food food = get(kitchenId, openid, id);
    foodMapper.deleteByIdInKitchen(kitchenId, id);
    cartMapper.deleteByFoodId(kitchenId, id);
    fileService.deleteIfExists(food.getImage());
  }

  private Food buildFood(String kitchenId, String name, String groupId, BigDecimal price, String description,
      String imageId) {
    Food food = new Food();
    food.setId(IdUtil.uid("f"));
    food.setKitchenId(kitchenId);
    food.setName(name.trim());
    food.setGroupId(groupId.trim());
    food.setPrice(price);
    food.setDescription(description == null ? "" : description.trim());
    food.setImage(imageId);
    food.setCreatedAt(System.currentTimeMillis());
    return food;
  }

  private void applyUpdates(String kitchenId, Food food, String name, String groupId, BigDecimal price,
      String description) {
    if (name != null) {
      if (name.trim().isEmpty()) {
        throw new BusinessException(400, "请填写食物名称");
      }
      food.setName(name.trim());
    }
    if (groupId != null) {
      foodGroupService.requireGroupInKitchen(kitchenId, groupId.trim());
      food.setGroupId(groupId.trim());
    }
    if (price != null) {
      if (price.compareTo(BigDecimal.ZERO) < 0) {
        throw new BusinessException(400, "请输入有效价格");
      }
      food.setPrice(price);
    }
    if (description != null) {
      food.setDescription(description.trim());
    }
  }

  private void replaceImage(Food food, String newImageId) {
    String oldImageId = food.getImage();
    food.setImage(newImageId);
    fileService.deleteIfExists(oldImageId);
  }

  private void validateFoodInput(String kitchenId, String name, String groupId, BigDecimal price,
      MultipartFile image, boolean requireImage) {
    validateFoodInputBytes(kitchenId, name, groupId, price,
        requireImage && (image == null || image.isEmpty()) ? null : new byte[0], requireImage);
    if (requireImage && (image == null || image.isEmpty())) {
      throw new BusinessException(400, "请上传食物照片");
    }
  }

  private void validateFoodInputBytes(String kitchenId, String name, String groupId, BigDecimal price,
      byte[] imageBytes, boolean requireImage) {
    if (name == null || name.trim().isEmpty()) {
      throw new BusinessException(400, "请填写食物名称");
    }
    if (groupId == null || groupId.trim().isEmpty()) {
      throw new BusinessException(400, "请选择分组");
    }
    foodGroupService.requireGroupInKitchen(kitchenId, groupId.trim());
    if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
      throw new BusinessException(400, "请输入有效价格");
    }
    if (requireImage && (imageBytes == null || imageBytes.length == 0)) {
      throw new BusinessException(400, "请上传食物照片");
    }
  }

  private byte[] decodeImageBase64(String imageBase64) {
    if (imageBase64 == null || imageBase64.trim().isEmpty()) {
      throw new BusinessException(400, "请上传食物照片");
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

  private String saveImage(MultipartFile image) throws IOException {
    String original = image.getOriginalFilename();
    String ext = ".jpg";
    if (original != null && original.contains(".")) {
      ext = original.substring(original.lastIndexOf('.'));
    }
    return saveImageBytes(image.getBytes(), ext);
  }

  private String saveImageBytes(byte[] imageBytes, String imageExt) {
    return fileService.save(imageBytes, FileService.contentTypeFromExt(normalizeImageExt(imageExt)));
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
