package com.gym.service.impl;
import com.gym.pojo.FoodItem;
import com.gym.mapper.MealRecordMapper;
import com.gym.pojo.MealRecord;
import com.gym.service.MealRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class MealRecordServiceImpl implements MealRecordService {

    @Autowired
    private MealRecordMapper mealRecordMapper;

    @Override
    public boolean addRecord(MealRecord record) {
        return mealRecordMapper.insert(record) > 0;
    }

    @Override
    public List<MealRecord> getRecordsByDateAndMeal(Integer memberAccount, LocalDate date, Integer mealType) {
        return mealRecordMapper.selectByMemberAndDate(memberAccount, date, mealType);
    }

    @Override
    public List<MealRecord> getRecordsByDate(Integer memberAccount, LocalDate date) {
        return mealRecordMapper.selectByMemberAndDateAll(memberAccount, date);
    }

    @Override
    public boolean deleteRecord(Integer id) {
        return mealRecordMapper.deleteById(id) > 0;
    }

    // MealRecordServiceImpl.java
    @Override
    public Map<String, Object> getMonthlySummary(Integer memberAccount) {
        // 1. 获取近30天的日期范围
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(29); // 共30天

        // 2. 查询所有记录
        List<MealRecord> records = mealRecordMapper.selectByMemberAndDateRange(memberAccount, startDate, endDate);

        // 3. 按日期分组，用于计算日均值（以有记录的天数为分母）
        Map<LocalDate, List<MealRecord>> groupedByDate = records.stream()
                .collect(Collectors.groupingBy(MealRecord::getRecordDate));

        int recordDays = groupedByDate.size(); // 有记录的天数

        // 4. 初始化累加变量（按天累加，再求平均）
        double totalCalories = 0.0;
        double totalProtein = 0.0;
        double totalCarbs = 0.0;
        double totalFat = 0.0;
        double totalFiber = 0.0;

        // 5. 遍历每一天，计算当天总营养，然后累加
        for (Map.Entry<LocalDate, List<MealRecord>> entry : groupedByDate.entrySet()) {
            List<MealRecord> dayRecords = entry.getValue();
            double dayCal = 0.0;
            double dayPro = 0.0;
            double dayCar = 0.0;
            double dayFat = 0.0;
            double dayFib = 0.0;

            for (MealRecord record : dayRecords) {
                // 获取份数
                double quantity = record.getQuantity() != null ? record.getQuantity().doubleValue() : 1.0;

                if (record.getFoodId() != null && record.getFoodId() == -1) {
                    // ---------- 自定义食物 ----------
                    // 从自定义字段读取营养（注意判空）
                    Double cal = record.getCustomCalories() != null ? record.getCustomCalories().doubleValue() : 0.0;
                    Double pro = record.getCustomProtein() != null ? record.getCustomProtein().doubleValue() : 0.0;
                    Double car = record.getCustomCarbs() != null ? record.getCustomCarbs().doubleValue() : 0.0;
                    Double fat = record.getCustomFat() != null ? record.getCustomFat().doubleValue() : 0.0;
                    Double fib = record.getCustomFiber() != null ? record.getCustomFiber().doubleValue() : 0.0;

                    dayCal += cal * quantity;
                    dayPro += pro * quantity;
                    dayCar += car * quantity;
                    dayFat += fat * quantity;
                    dayFib += fib * quantity;
                } else {
                    // ---------- 系统食物 ----------
                    FoodItem food = record.getFoodItem();
                    if (food != null) {
                        dayCal += food.getCaloriesPerUnit().doubleValue() * quantity;
                        dayPro += food.getProteinPerUnit().doubleValue() * quantity;
                        dayCar += food.getCarbsPerUnit().doubleValue() * quantity;
                        dayFat += food.getFatPerUnit().doubleValue() * quantity;
                        dayFib += food.getFiberPerUnit().doubleValue() * quantity;
                    }
                    // 如果 food 为 null，则忽略（可能数据异常）
                }
            }

            // 累加该天的营养
            totalCalories += dayCal;
            totalProtein += dayPro;
            totalCarbs += dayCar;
            totalFat += dayFat;
            totalFiber += dayFib;
        }

        // 6. 计算日均值（有记录的天数作为分母）
        double avgCalories = recordDays == 0 ? 0.0 : totalCalories / recordDays;
        double avgProtein = recordDays == 0 ? 0.0 : totalProtein / recordDays;
        double avgCarbs = recordDays == 0 ? 0.0 : totalCarbs / recordDays;
        double avgFat = recordDays == 0 ? 0.0 : totalFat / recordDays;
        double avgFiber = recordDays == 0 ? 0.0 : totalFiber / recordDays;

        // 7. 计算供能比（蛋白质、碳水、脂肪各占总热量的百分比）
        double proteinRatio = 0.0, carbsRatio = 0.0, fatRatio = 0.0;
        if (avgCalories > 0) {
            proteinRatio = (avgProtein * 4) / avgCalories;   // 1g蛋白质=4kcal
            carbsRatio = (avgCarbs * 4) / avgCalories;       // 1g碳水=4kcal
            fatRatio = (avgFat * 9) / avgCalories;           // 1g脂肪=9kcal
        }

        // 8. 组装返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("totalDays", 30);
        result.put("recordDays", recordDays);
        result.put("avgCalories", avgCalories);
        result.put("avgProtein", avgProtein);
        result.put("avgCarbs", avgCarbs);
        result.put("avgFat", avgFat);
        result.put("avgFiber", avgFiber);
        result.put("proteinRatio", proteinRatio);
        result.put("carbsRatio", carbsRatio);
        result.put("fatRatio", fatRatio);

        return result;
    }
}