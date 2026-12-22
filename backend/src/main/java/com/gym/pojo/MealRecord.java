package com.gym.pojo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class MealRecord {
    private Integer id;
    private Integer memberAccount;
    private LocalDate recordDate;
    private Integer mealType; // 1早餐 2午餐 3晚餐
    private Integer foodId;
    private BigDecimal quantity;
    private LocalDateTime createdAt;

    // 关联查询用（非数据库字段）
    private FoodItem foodItem;
    // ---------- 新增：自定义食品字段 ----------
    private String customFoodName;
    private BigDecimal customCalories;
    private BigDecimal customProtein;
    private BigDecimal customCarbs;
    private BigDecimal customFat;
    private BigDecimal customFiber;
    private String customUnit;
}