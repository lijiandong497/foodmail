package com.tencent.wxcloudrun.service;

import com.tencent.wxcloudrun.config.BusinessException;
import com.tencent.wxcloudrun.dao.*;
import com.tencent.wxcloudrun.model.Food;
import com.tencent.wxcloudrun.model.FoodGroup;
import com.tencent.wxcloudrun.model.Kitchen;
import com.tencent.wxcloudrun.model.KitchenMember;
import com.tencent.wxcloudrun.util.IdUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;

@Service
public class KitchenService {
  private static final String INVITE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

  private final KitchenMapper kitchenMapper;
  private final KitchenMemberMapper kitchenMemberMapper;
  private final FoodGroupMapper foodGroupMapper;
  private final FoodMapper foodMapper;
  private final CartMapper cartMapper;
  private final OrderMapper orderMapper;
  private final FileService fileService;
  private final Random random = new Random();

  public KitchenService(KitchenMapper kitchenMapper, KitchenMemberMapper kitchenMemberMapper,
      FoodGroupMapper foodGroupMapper, FoodMapper foodMapper, CartMapper cartMapper, OrderMapper orderMapper,
      FileService fileService) {
    this.kitchenMapper = kitchenMapper;
    this.kitchenMemberMapper = kitchenMemberMapper;
    this.foodGroupMapper = foodGroupMapper;
    this.foodMapper = foodMapper;
    this.cartMapper = cartMapper;
    this.orderMapper = orderMapper;
    this.fileService = fileService;
  }

  public Kitchen getForMember(String kitchenId, String openid) {
    requireMember(kitchenId, openid);
    Kitchen kitchen = kitchenMapper.findById(kitchenId);
    if (kitchen == null) {
      throw new BusinessException(404, "厨房不存在");
    }
    KitchenMember member = kitchenMemberMapper.findByKitchenAndOpenid(kitchenId, openid);
    kitchen.setRole(member.getRole());
    kitchen.setMemberCount(kitchenMemberMapper.countByKitchenId(kitchenId));
    kitchen.setInviteCode(null);
    kitchen.setOwnerOpenid(null);
    return kitchen;
  }

  public List<Kitchen> listMine(String openid) {
    List<Kitchen> list = kitchenMapper.findByOpenid(openid);
    for (Kitchen kitchen : list) {
      kitchen.setInviteCode(null);
      kitchen.setOwnerOpenid(null);
    }
    return list;
  }

  @Transactional
  public Kitchen create(String openid, String name) {
    if (name == null || name.trim().isEmpty()) {
      throw new BusinessException(400, "请填写厨房名称");
    }
    Kitchen kitchen = new Kitchen();
    kitchen.setId(IdUtil.uid("k"));
    kitchen.setName(name.trim());
    kitchen.setInviteCode(generateInviteCode());
    kitchen.setOwnerOpenid(openid);
    kitchen.setCreatedAt(System.currentTimeMillis());
    kitchenMapper.insert(kitchen);

    KitchenMember owner = new KitchenMember();
    owner.setKitchenId(kitchen.getId());
    owner.setOpenid(openid);
    owner.setNickname("");
    owner.setRole("owner");
    owner.setBalance(BigDecimal.ZERO);
    owner.setJoinedAt(System.currentTimeMillis());
    kitchenMemberMapper.insert(owner);

    seedDefaultGroups(kitchen.getId());
    kitchen.setRole("owner");
    kitchen.setMemberCount(1);
    kitchen.setInviteCode(null);
    return kitchen;
  }

  @Transactional
  public Kitchen joinById(String openid, String kitchenId) {
    if (openid == null || openid.trim().isEmpty() || "anonymous".equals(openid)) {
      throw new BusinessException(401, "请先登录");
    }
    if (kitchenId == null || kitchenId.trim().isEmpty()) {
      throw new BusinessException(400, "邀请无效");
    }
    Kitchen kitchen = kitchenMapper.findById(kitchenId.trim());
    if (kitchen == null) {
      throw new BusinessException(404, "厨房不存在或邀请已失效");
    }
    KitchenMember existing = kitchenMemberMapper.findByKitchenAndOpenid(kitchen.getId(), openid);
    if (existing != null) {
      kitchen.setRole(existing.getRole());
      kitchen.setMemberCount(kitchenMemberMapper.countByKitchenId(kitchen.getId()));
      kitchen.setInviteCode(null);
      kitchen.setOwnerOpenid(null);
      return kitchen;
    }
    KitchenMember member = new KitchenMember();
    member.setKitchenId(kitchen.getId());
    member.setOpenid(openid);
    member.setNickname("");
    member.setRole("member");
    member.setBalance(BigDecimal.ZERO);
    member.setJoinedAt(System.currentTimeMillis());
    kitchenMemberMapper.insert(member);
    kitchen.setRole("member");
    kitchen.setMemberCount(kitchenMemberMapper.countByKitchenId(kitchen.getId()));
    kitchen.setInviteCode(null);
    kitchen.setOwnerOpenid(null);
    return kitchen;
  }

  /** 分享邀请预览：仅返回名称，不暴露成员数等详情；非成员不能查看厨房内容 */
  public java.util.Map<String, Object> preview(String kitchenId) {
    Kitchen kitchen = kitchenMapper.findById(kitchenId);
    if (kitchen == null) {
      throw new BusinessException(404, "厨房不存在或邀请已失效");
    }
    java.util.Map<String, Object> data = new java.util.HashMap<>();
    data.put("id", kitchen.getId());
    data.put("name", kitchen.getName());
    return data;
  }

  public Kitchen rename(String kitchenId, String openid, String name) {
    requireOwner(kitchenId, openid);
    if (name == null || name.trim().isEmpty()) {
      throw new BusinessException(400, "请填写厨房名称");
    }
    kitchenMapper.updateName(kitchenId, name.trim());
    return getForMember(kitchenId, openid);
  }

  public List<KitchenMember> listMembers(String kitchenId, String openid) {
    requireMember(kitchenId, openid);
    return kitchenMemberMapper.findByKitchenId(kitchenId);
  }

  public KitchenMember updateMemberBalance(String kitchenId, String operatorOpenid, String targetOpenid,
      BigDecimal balance) {
    requireOwner(kitchenId, operatorOpenid);
    if (balance == null || balance.compareTo(BigDecimal.ZERO) < 0) {
      throw new BusinessException(400, "余额不能为负数");
    }
    KitchenMember member = kitchenMemberMapper.findByKitchenAndOpenid(kitchenId, targetOpenid);
    if (member == null) {
      throw new BusinessException(404, "成员不存在");
    }
    kitchenMemberMapper.updateBalance(kitchenId, targetOpenid, balance);
    member.setBalance(balance);
    return member;
  }

  /**
   * 更新昵称/厨房备注。本人可改自己的昵称；厨房主可改任意成员显示名。
   */
  public KitchenMember updateMemberNickname(String kitchenId, String operatorOpenid, String targetOpenid,
      String nickname) {
    requireMember(kitchenId, operatorOpenid);
    if (nickname == null || nickname.trim().isEmpty()) {
      throw new BusinessException(400, "请填写昵称");
    }
    String name = nickname.trim();
    if (name.length() > 32) {
      throw new BusinessException(400, "昵称过长");
    }
    if (!operatorOpenid.equals(targetOpenid)) {
      requireOwner(kitchenId, operatorOpenid);
    }
    KitchenMember member = kitchenMemberMapper.findByKitchenAndOpenid(kitchenId, targetOpenid);
    if (member == null) {
      throw new BusinessException(404, "成员不存在");
    }
    kitchenMemberMapper.updateNickname(kitchenId, targetOpenid, name);
    member.setNickname(name);
    return member;
  }

  @Transactional
  public void dissolve(String kitchenId, String openid) {
    requireOwner(kitchenId, openid);
    deleteKitchenData(kitchenId);
    kitchenMapper.deleteById(kitchenId);
  }

  @Transactional
  public void leave(String kitchenId, String openid) {
    KitchenMember member = requireMember(kitchenId, openid);
    if ("owner".equals(member.getRole())) {
      throw new BusinessException(400, "厨房主请先注销厨房或转移权限");
    }
    kitchenMemberMapper.deleteByKitchenAndOpenid(kitchenId, openid);
    cartMapper.clearByKitchenAndClient(kitchenId, openid);
  }

  public KitchenMember requireMember(String kitchenId, String openid) {
    if (kitchenId == null || kitchenId.trim().isEmpty()) {
      throw new BusinessException(400, "请先选择厨房");
    }
    if (openid == null || openid.trim().isEmpty() || "anonymous".equals(openid)) {
      throw new BusinessException(401, "请先登录");
    }
    KitchenMember member = kitchenMemberMapper.findByKitchenAndOpenid(kitchenId.trim(), openid);
    if (member == null) {
      throw new BusinessException(403, "您不是该厨房成员，无法访问");
    }
    return member;
  }

  /** 校验当前用户是否可访问该厨房（必须是厨房主或成员） */
  public void assertKitchenAccess(String kitchenId, String openid) {
    requireMember(kitchenId, openid);
  }

  public void requireOwner(String kitchenId, String openid) {
    KitchenMember member = requireMember(kitchenId, openid);
    if (!"owner".equals(member.getRole())) {
      throw new BusinessException(403, "仅厨房主可操作");
    }
  }

  public BigDecimal getMemberBalance(String kitchenId, String openid) {
    return requireMember(kitchenId, openid).getBalance();
  }

  public void deductBalance(String kitchenId, String openid, BigDecimal amount) {
    requireMember(kitchenId, openid);
    if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
      return;
    }
    int updated = kitchenMemberMapper.deductBalance(kitchenId, openid, amount);
    if (updated == 0) {
      throw new BusinessException(400, "余额不足，请联系厨房主充值");
    }
  }

  private void deleteKitchenData(String kitchenId) {
    orderMapper.deleteItemsByKitchenId(kitchenId);
    orderMapper.deleteByKitchenId(kitchenId);
    cartMapper.clearByKitchenId(kitchenId);
    List<Food> foods = foodMapper.findAllByKitchenId(kitchenId, null);
    for (Food food : foods) {
      fileService.deleteIfExists(food.getImage());
    }
    foodMapper.deleteByKitchenId(kitchenId);
    foodGroupMapper.deleteByKitchenId(kitchenId);
    kitchenMemberMapper.deleteByKitchenId(kitchenId);
  }

  private void seedDefaultGroups(String kitchenId) {
    long now = System.currentTimeMillis();
    insertGroup(kitchenId, "热菜", now);
    insertGroup(kitchenId, "凉菜", now + 1);
    insertGroup(kitchenId, "饮品", now + 2);
  }

  private void insertGroup(String kitchenId, String name, long createdAt) {
    FoodGroup group = new FoodGroup();
    group.setId(IdUtil.uid("g"));
    group.setKitchenId(kitchenId);
    group.setName(name);
    group.setCreatedAt(createdAt);
    foodGroupMapper.insert(group);
  }

  private String generateInviteCode() {
    for (int attempt = 0; attempt < 10; attempt++) {
      StringBuilder code = new StringBuilder();
      for (int i = 0; i < 6; i++) {
        code.append(INVITE_CHARS.charAt(random.nextInt(INVITE_CHARS.length())));
      }
      if (kitchenMapper.findByInviteCode(code.toString()) == null) {
        return code.toString();
      }
    }
    throw new BusinessException(500, "邀请码生成失败，请重试");
  }
}
