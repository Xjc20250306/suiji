package com.suiji.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * AI 解析出的单条记录（与大模型返回的 JSON 字段对应）。
 * 所有字段可空，由 type 决定哪些有效。
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ParsedRecord {
    public String type;          // EXPENSE/DIET/FITNESS/STUDY

    // 账单
    public Double amount;
    public String category;
    public String direction;     // EXPENSE/INCOME
    public String note;

    // 饮食
    public String foodName;
    public String foodAmount;
    public Integer calories;
    public String mealType;      // BREAKFAST/LUNCH/DINNER/SNACK

    // 健身
    public String sport;
    public Integer duration;
    public Double distance;
    public Integer caloriesBurned;

    // 学习
    public String subject;
    public String content;
}
