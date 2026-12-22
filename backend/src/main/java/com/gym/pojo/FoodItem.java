package com.gym.pojo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class FoodItem {
    private Integer id;
    private String name;
    private BigDecimal caloriesPerUnit;
    private BigDecimal proteinPerUnit;
    private BigDecimal carbsPerUnit;
    private BigDecimal fatPerUnit;
    private BigDecimal fiberPerUnit;
    private String unit;
    private BigDecimal defaultQuantity;
    private Integer creator;      // 新增：0=系统，>0为会员账号
    private Integer isCustom;
}