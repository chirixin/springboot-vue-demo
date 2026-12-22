package com.gym.pojo;

import lombok.Data;
import org.intellij.lang.annotations.Pattern;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDate;

@Data
public class Member {
    private Integer memberAccount;
    private String memberPassword;
    private String memberName;
    private String memberGender;
    private Integer memberAge;
    private Integer memberHeight;
    private Integer memberWeight;
    private Long memberPhone;
    private String cardTime;
    private Integer cardClass;
    private Integer cardNextClass;
    private String avatar;  // 新增字段
    private Integer initialGoalWeight;
    private Integer targetWeight;
    private LocalDate targetDate;
    private Integer goalType; // 1-减脂，2-增肌
}