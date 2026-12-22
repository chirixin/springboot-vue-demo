package com.gym.mapper;

import com.gym.pojo.FoodItem;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface FoodItemMapper {
    List<FoodItem> findAll();
    FoodItem selectById(Integer id);
    // 新增：查询会员可用食品（系统 + 个人自定义）
    List<FoodItem> selectAvailableForMember(Integer memberAccount);
    int insert(FoodItem foodItem);   // 新增插入方法
}