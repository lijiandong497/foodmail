package com.tencent.wxcloudrun.service;

import com.tencent.wxcloudrun.config.BusinessException;
import com.tencent.wxcloudrun.dao.CartMapper;
import com.tencent.wxcloudrun.dao.FoodGroupMapper;
import com.tencent.wxcloudrun.dao.FoodMapper;
import com.tencent.wxcloudrun.model.Food;
import com.tencent.wxcloudrun.util.IdUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
public class FoodService {
  private final FoodMapper foodMapper;
  private final FoodGroupMapper foodGroupMapper;
  private final CartMapper cartMapper;
  private final Path uploadDir;

  public FoodService(FoodMapper foodMapper, FoodGroupMapper foodGroupMapper, CartMapper cartMapper,
      @Value("${upload.dir}") String uploadDir) throws IOException {
    this.foodMapper = foodMapper;
    this.foodGroupMapper = foodGroupMapper;
    this.cartMapper = cartMapper;
    this.uploadDir = Paths.get(uploadDir);
    Files.createDirectories(this.uploadDir);
  }

  public List<Food> list(String groupId) {
    return foodMapper.findAll(groupId);
  }

  public Food get(String id) {
    Food food = foodMapper.findById(id);
    if (food == null) {
      throw new BusinessException(404, "食物不存在");
    }
    return food;
  }

  public Food create(String name, String groupId, BigDecimal price, String description, MultipartFile image)
      throws IOException {
    validateFoodInput(name, groupId, price, image, true);
    Food food = new Food();
    food.setId(IdUtil.uid("f"));
    food.setName(name.trim());
    food.setGroupId(groupId.trim());
    food.setPrice(price);
    food.setDescription(description == null ? "" : description.trim());
    food.setImage(saveImage(image));
    food.setCreatedAt(System.currentTimeMillis());
    foodMapper.insert(food);
    return food;
  }

  public Food update(String id, String name, String groupId, BigDecimal price, String description,
      MultipartFile image) throws IOException {
    Food food = get(id);
    if (name != null) {
      if (name.trim().isEmpty()) {
        throw new BusinessException(400, "请填写食物名称");
      }
      food.setName(name.trim());
    }
    if (groupId != null) {
      if (foodGroupMapper.findById(groupId.trim()) == null) {
        throw new BusinessException(400, "分组不存在");
      }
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
    if (image != null && !image.isEmpty()) {
      food.setImage(saveImage(image));
    }
    foodMapper.update(food);
    return food;
  }

  public void delete(String id) {
    get(id);
    foodMapper.deleteById(id);
    cartMapper.deleteByFoodId(id);
  }

  private void validateFoodInput(String name, String groupId, BigDecimal price, MultipartFile image, boolean requireImage) {
    if (name == null || name.trim().isEmpty()) {
      throw new BusinessException(400, "请填写食物名称");
    }
    if (groupId == null || groupId.trim().isEmpty()) {
      throw new BusinessException(400, "请选择分组");
    }
    if (foodGroupMapper.findById(groupId.trim()) == null) {
      throw new BusinessException(400, "分组不存在");
    }
    if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
      throw new BusinessException(400, "请输入有效价格");
    }
    if (requireImage && (image == null || image.isEmpty())) {
      throw new BusinessException(400, "请上传食物照片");
    }
  }

  private String saveImage(MultipartFile image) throws IOException {
    String original = image.getOriginalFilename();
    String ext = ".jpg";
    if (original != null && original.contains(".")) {
      ext = original.substring(original.lastIndexOf('.'));
    }
    String filename = System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 6) + ext;
    Files.write(uploadDir.resolve(filename), image.getBytes());
    return filename;
  }
}
