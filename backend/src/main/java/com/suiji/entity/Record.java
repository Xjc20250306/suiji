package com.suiji.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 记录实体（单表宽表设计）。
 * 公共字段 + 各类型专属可空字段。type 决定哪些字段有效。
 */
@Entity
@Table(name = "record", indexes = {
        @Index(name = "idx_user_type", columnList = "user_id,type"),
        @Index(name = "idx_user_time", columnList = "user_id,happened_at")
})
public class Record {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RecordType type;

    /** AI 解析的原始句子 */
    @Column(name = "raw_text", length = 500)
    private String rawText;

    @Column(name = "happened_at", nullable = false)
    private LocalDateTime happenedAt = LocalDateTime.now();

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // —— 账单 EXPENSE ——
    private BigDecimal amount;
    @Column(length = 50)
    private String category;
    /** EXPENSE 支出 / INCOME 收入 */
    @Column(length = 10)
    private String direction;
    @Column(length = 255)
    private String note;

    // —— 饮食 DIET ——
    @Column(name = "food_name", length = 100)
    private String foodName;
    @Column(name = "food_amount", length = 50)
    private String foodAmount;
    private Integer calories;
    @Column(name = "meal_type", length = 20)
    private String mealType;

    // —— 健身 FITNESS ——
    @Column(length = 50)
    private String sport;
    /** 时长（分钟），饮食/学习也可复用 */
    private Integer duration;
    private BigDecimal distance;
    @Column(name = "calories_burned")
    private Integer caloriesBurned;

    // —— 学习 STUDY ——
    @Column(length = 50)
    private String subject;
    @Column(length = 255)
    private String content;

    // —— getters / setters ——
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public RecordType getType() { return type; }
    public void setType(RecordType type) { this.type = type; }
    public String getRawText() { return rawText; }
    public void setRawText(String rawText) { this.rawText = rawText; }
    public LocalDateTime getHappenedAt() { return happenedAt; }
    public void setHappenedAt(LocalDateTime happenedAt) { this.happenedAt = happenedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDirection() { return direction; }
    public void setDirection(String direction) { this.direction = direction; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public String getFoodName() { return foodName; }
    public void setFoodName(String foodName) { this.foodName = foodName; }
    public String getFoodAmount() { return foodAmount; }
    public void setFoodAmount(String foodAmount) { this.foodAmount = foodAmount; }
    public Integer getCalories() { return calories; }
    public void setCalories(Integer calories) { this.calories = calories; }
    public String getMealType() { return mealType; }
    public void setMealType(String mealType) { this.mealType = mealType; }
    public String getSport() { return sport; }
    public void setSport(String sport) { this.sport = sport; }
    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { this.duration = duration; }
    public BigDecimal getDistance() { return distance; }
    public void setDistance(BigDecimal distance) { this.distance = distance; }
    public Integer getCaloriesBurned() { return caloriesBurned; }
    public void setCaloriesBurned(Integer caloriesBurned) { this.caloriesBurned = caloriesBurned; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
