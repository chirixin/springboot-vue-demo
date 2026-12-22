package com.gym.service;

import com.gym.pojo.FoodItem;
import java.util.List;

public interface FoodItemService {
    List<FoodItem> findAll();
    FoodItem getById(Integer id);
    // 查询会员可用的食品（系统 + 自己的自定义）
    List<FoodItem> findAvailableForMember(Integer memberAccount);

    // 新增自定义食品
    boolean addCustomFood(FoodItem foodItem, Integer memberAccount);
}