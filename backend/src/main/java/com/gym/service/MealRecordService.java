package com.gym.service;

import com.gym.pojo.MealRecord;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface MealRecordService {
    boolean addRecord(MealRecord record);
    List<MealRecord> getRecordsByDateAndMeal(Integer memberAccount, LocalDate date, Integer mealType);
    List<MealRecord> getRecordsByDate(Integer memberAccount, LocalDate date);
    boolean deleteRecord(Integer id);   // 新增
    /**
     * 获取近30天（含今天）的饮食汇总统计
     */
    Map<String, Object> getMonthlySummary(Integer memberAccount);
}