package com.gym.mapper;

import com.gym.pojo.MealRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface MealRecordMapper {
    int insert(MealRecord record);
    List<MealRecord> selectByMemberAndDate(@Param("memberAccount") Integer memberAccount,
                                           @Param("recordDate") LocalDate recordDate,
                                           @Param("mealType") Integer mealType);
    List<MealRecord> selectByMemberAndDateAll(@Param("memberAccount") Integer memberAccount,
                                              @Param("recordDate") LocalDate recordDate);
    // 新增：根据ID删除记录
    int deleteById(@Param("id") Integer id);

    // MealRecordMapper.java
    List<MealRecord> selectByMemberAndDateRange(@Param("memberAccount") Integer memberAccount,
                                                @Param("startDate") LocalDate startDate,
                                                @Param("endDate") LocalDate endDate);
}