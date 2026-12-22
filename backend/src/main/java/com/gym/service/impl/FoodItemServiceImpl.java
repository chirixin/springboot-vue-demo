package com.gym.service.impl;

import com.gym.mapper.FoodItemMapper;
import com.gym.pojo.FoodItem;
import com.gym.service.FoodItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FoodItemServiceImpl implements FoodItemService {
    @Autowired
    private FoodItemMapper foodItemMapper;

    @Override
    public List<FoodItem> findAll() {
        return foodItemMapper.findAll();
    }

    @Override
    public FoodItem getById(Integer id) {
        return foodItemMapper.selectById(id);
    }

    @Override
    public List<FoodItem> findAvailableForMember(Integer memberAccount) {
        return foodItemMapper.selectAvailableForMember(memberAccount);
    }

    @Override
    public boolean addCustomFood(FoodItem foodItem, Integer memberAccount) {
        foodItem.setCreator(memberAccount);
        foodItem.setIsCustom(1);
        return foodItemMapper.insert(foodItem) > 0;
    }
}