package com.suiji.app.model;

/**
 * 与后端 Record 对应的数据模型（Gson 反序列化用）。
 */
public class ApiRecord {
    public Long id;
    public Long userId;
    public String type;        // EXPENSE/DIET/FITNESS/STUDY
    public String rawText;
    public String happenedAt;  // 记录发生时间
    public String createdAt;   // 创建时间

    // 账单
    public Double amount;
    public String category;
    public String direction;
    public String note;

    // 饮食
    public String foodName;
    public String foodAmount;
    public Integer calories;
    public String mealType;

    // 健身
    public String sport;
    public Integer duration;
    public Double distance;
    public Integer caloriesBurned;

    // 学习
    public String subject;
    public String content;

    /** 生成一条用于列表展示的摘要文本。 */
    public String summary() {
        if (type == null) return "";
        switch (type) {
            case "EXPENSE":
                return String.format("💰 %s %.2f元 %s",
                        category == null ? "消费" : category,
                        amount == null ? 0 : amount,
                        note == null ? "" : note);
            case "DIET":
                return String.format("🍜 %s %s ≈%d kcal",
                        foodName == null ? "" : foodName,
                        foodAmount == null ? "" : foodAmount,
                        calories == null ? 0 : calories);
            case "FITNESS":
                return String.format("🏃 %s %d分钟 ≈%d kcal",
                        sport == null ? "" : sport,
                        duration == null ? 0 : duration,
                        caloriesBurned == null ? 0 : caloriesBurned);
            case "STUDY":
                return String.format("📚 %s %d分钟 %s",
                        subject == null ? "" : subject,
                        duration == null ? 0 : duration,
                        content == null ? "" : content);
            default:
                return type;
        }
    }
}
