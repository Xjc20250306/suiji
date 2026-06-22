package com.suiji.service;

import com.suiji.entity.Record;
import com.suiji.entity.RecordType;
import com.suiji.repository.RecordRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * AI 健康分析：汇总最近 7 天的饮食/运动数据，调用大模型给出分析与建议。
 */
@Service
public class AnalysisService {

    private final RecordRepository recordRepository;
    private final LlmClient llm;

    public AnalysisService(RecordRepository recordRepository, LlmClient llm) {
        this.recordRepository = recordRepository;
        this.llm = llm;
    }

    private static final String SYSTEM = """
            你是一位专业、友好的健康与体重管理顾问。
            用户会给你今天的饮食摄入与运动消耗数据。请基于数据做简洁分析并给出实用建议。
            要求：
            1. 先一句话总结今天的热量平衡（摄入 vs 消耗）状态；
            2. 指出 1-2 个值得注意的点（如摄入偏高、运动不足等）；
            3. 给出 2-3 条具体可执行的建议（饮食/运动方面）；
            4. 语气鼓励、不焦虑，控制在 150 字以内，用中文，分点用「· 」开头。
            不要输出 JSON，直接输出自然语言。
            """;

    /** 生成「今天」的健康分析文本。 */
    public String analyzeHealth(Long userId) {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = LocalDate.now().plusDays(1).atStartOfDay();
        List<Record> records = recordRepository
                .findByUserIdAndHappenedAtBetweenOrderByHappenedAtDesc(userId, start, end);

        int intake = 0, burned = 0, dietCount = 0, fitnessCount = 0;
        StringBuilder detail = new StringBuilder();
        for (Record r : records) {
            if (r.getType() == RecordType.DIET) {
                dietCount++;
                int cal = r.getCalories() == null ? 0 : r.getCalories();
                intake += cal;
                detail.append("· 饮食：").append(r.getFoodName())
                        .append(" ").append(cal).append("kcal\n");
            } else if (r.getType() == RecordType.FITNESS) {
                fitnessCount++;
                int cal = r.getCaloriesBurned() == null ? 0 : r.getCaloriesBurned();
                burned += cal;
                detail.append("· 运动：").append(r.getSport())
                        .append(" ").append(r.getDuration() == null ? 0 : r.getDuration())
                        .append("分钟 消耗").append(cal).append("kcal\n");
            }
        }

        if (dietCount == 0 && fitnessCount == 0) {
            return "今天还没有饮食或运动记录哦～先在首页用一句话记几笔，再来看 AI 分析吧！";
        }

        String userMsg = String.format(
                "今天的数据汇总：\n总摄入约 %d kcal（%d 条饮食），总消耗约 %d kcal（%d 次运动），净热量约 %d kcal。\n明细：\n%s",
                intake, dietCount, burned, fitnessCount, intake - burned, detail);

        return llm.chat(SYSTEM, userMsg, false);
    }
}
