package com.suiji.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.suiji.dto.ParsedRecord;
import com.suiji.dto.ParseResult;
import com.suiji.entity.Record;
import com.suiji.entity.RecordType;
import com.suiji.repository.RecordRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 核心服务：调用大模型将自然语言解析为结构化记录并入库。
 */
@Service
public class ParseService {

    private final RecordRepository recordRepository;
    private final LlmClient llm;
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${llm.json-object:true}")
    private boolean jsonObject;

    public ParseService(RecordRepository recordRepository, LlmClient llm) {
        this.recordRepository = recordRepository;
        this.llm = llm;
    }

    /** 系统提示词：约定输出格式、分类枚举、热量估算与缺省处理。 */
    private String systemPrompt() {
        return """
            你是一个生活记录解析助手。用户会用自然语言描述一天里发生的事，
            可能同时包含「消费、饮食、运动、学习」多类信息。请把它拆解成结构化记录。

            今天的日期是 %s。

            只输出一个 JSON 对象，不要任何额外文字或 Markdown 代码块，格式为：
            {"records": [ {记录1}, {记录2}, ... ]}

            每条记录必须含 type 字段，取值之一：EXPENSE(消费) / DIET(饮食) / FITNESS(运动) / STUDY(学习)。
            按类型填写以下字段（不相关的字段省略）：
            - EXPENSE: amount(数字,元), category(餐饮/交通/购物/娱乐/居住/医疗/其他),
                       direction(EXPENSE支出/INCOME收入,默认EXPENSE), note
            - DIET:    foodName(食物名), foodAmount(份量描述), calories(估算热量kcal,整数),
                       mealType(BREAKFAST/LUNCH/DINNER/SNACK,按时间推断)
            - FITNESS: sport(运动名), duration(时长分钟,整数), distance(距离km,可空),
                       caloriesBurned(估算消耗kcal,整数)
            - STUDY:   subject(科目), duration(时长分钟,整数), content(学习内容)

            热量、消耗等数据请按常识合理估算。一句话可能产生多条不同 type 的记录。
            若完全无法识别任何记录，返回 {"records": []}。
            """.formatted(LocalDate.now());
    }

    /**
     * 解析自然语言文本并保存为记录。
     * @return 实际保存的记录列表
     */
    public List<Record> parseAndSave(Long userId, String text) {
        String content = stripCodeFence(llm.chat(systemPrompt(), text, jsonObject).trim());

        ParseResult result;
        try {
            result = mapper.readValue(content, ParseResult.class);
        } catch (Exception e) {
            throw new RuntimeException("AI 返回内容解析失败: " + content, e);
        }
        if (result.records == null) {
            return List.of();
        }

        List<Record> toSave = new ArrayList<>();
        for (ParsedRecord pr : result.records) {
            Record r = toEntity(userId, text, pr);
            if (r != null) toSave.add(r);
        }
        return recordRepository.saveAll(toSave);
    }

    /** 去除可能存在的 ```json ... ``` 代码块包裹。 */
    private String stripCodeFence(String s) {
        if (s.startsWith("```")) {
            int firstNl = s.indexOf('\n');
            if (firstNl >= 0) s = s.substring(firstNl + 1);
            if (s.endsWith("```")) s = s.substring(0, s.length() - 3);
        }
        return s.trim();
    }

    private Record toEntity(Long userId, String rawText, ParsedRecord pr) {
        if (pr.type == null) return null;
        RecordType type;
        try {
            type = RecordType.valueOf(pr.type.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
        Record r = new Record();
        r.setUserId(userId);
        r.setType(type);
        r.setRawText(rawText);
        r.setHappenedAt(LocalDateTime.now());

        switch (type) {
            case EXPENSE -> {
                if (pr.amount != null) r.setAmount(BigDecimal.valueOf(pr.amount));
                r.setCategory(pr.category);
                r.setDirection(pr.direction != null ? pr.direction : "EXPENSE");
                r.setNote(pr.note);
            }
            case DIET -> {
                r.setFoodName(pr.foodName);
                r.setFoodAmount(pr.foodAmount);
                r.setCalories(pr.calories);
                r.setMealType(pr.mealType);
            }
            case FITNESS -> {
                r.setSport(pr.sport);
                r.setDuration(pr.duration);
                if (pr.distance != null) r.setDistance(BigDecimal.valueOf(pr.distance));
                r.setCaloriesBurned(pr.caloriesBurned);
            }
            case STUDY -> {
                r.setSubject(pr.subject);
                r.setDuration(pr.duration);
                r.setContent(pr.content);
            }
        }
        return r;
    }
}
