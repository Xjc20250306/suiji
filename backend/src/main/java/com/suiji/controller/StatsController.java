package com.suiji.controller;

import com.suiji.entity.Record;
import com.suiji.entity.RecordType;
import com.suiji.repository.RecordRepository;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计接口。先实现「今日概览」，其余（月度收支、热量趋势）可按相同模式扩展。
 */
@RestController
@RequestMapping("/api/stats")
@CrossOrigin
public class StatsController {

    private final RecordRepository recordRepository;

    public StatsController(RecordRepository recordRepository) {
        this.recordRepository = recordRepository;
    }

    /** 今日概览：当日支出总额、摄入热量、运动时长、学习时长。 */
    @GetMapping("/overview")
    public Map<String, Object> overview(
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId) {

        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = start.plusDays(1);
        List<Record> today = recordRepository
                .findByUserIdAndHappenedAtBetweenOrderByHappenedAtDesc(userId, start, end);

        BigDecimal expense = BigDecimal.ZERO;
        int calories = 0, exerciseMin = 0, studyMin = 0;
        for (Record r : today) {
            if (r.getType() == RecordType.EXPENSE && r.getAmount() != null
                    && !"INCOME".equals(r.getDirection())) {
                expense = expense.add(r.getAmount());
            } else if (r.getType() == RecordType.DIET && r.getCalories() != null) {
                calories += r.getCalories();
            } else if (r.getType() == RecordType.FITNESS && r.getDuration() != null) {
                exerciseMin += r.getDuration();
            } else if (r.getType() == RecordType.STUDY && r.getDuration() != null) {
                studyMin += r.getDuration();
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("expense", expense);
        result.put("calories", calories);
        result.put("exerciseMin", exerciseMin);
        result.put("studyMin", studyMin);
        result.put("count", today.size());
        return result;
    }

    /**
     * 最近 N 天的每日汇总（含无记录的空白天）。返回按日期倒序的列表。
     * 每项：{date, expense, calories, exerciseMin, studyMin, count}
     */
    @GetMapping("/daily")
    public List<Map<String, Object>> daily(
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId,
            @RequestParam(defaultValue = "7") int days) {

        if (days < 1) days = 1;
        if (days > 31) days = 31;
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.minusDays(days - 1).atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();

        List<Record> records = recordRepository
                .findByUserIdAndHappenedAtBetweenOrderByHappenedAtDesc(userId, start, end);

        // 按日期聚合：[0]支出 [1]热量 [2]运动分钟 [3]学习分钟 [4]条数
        Map<LocalDate, double[]> agg = new LinkedHashMap<>();
        for (Record r : records) {
            LocalDate d = r.getHappenedAt().toLocalDate();
            double[] a = agg.computeIfAbsent(d, k -> new double[5]);
            switch (r.getType()) {
                case EXPENSE -> {
                    if (r.getAmount() != null && !"INCOME".equals(r.getDirection()))
                        a[0] += r.getAmount().doubleValue();
                }
                case DIET -> { if (r.getCalories() != null) a[1] += r.getCalories(); }
                case FITNESS -> { if (r.getDuration() != null) a[2] += r.getDuration(); }
                case STUDY -> { if (r.getDuration() != null) a[3] += r.getDuration(); }
            }
            a[4] += 1;
        }

        // 逐天输出（今天 -> 过去），空白天补 0
        List<Map<String, Object>> list = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            LocalDate d = today.minusDays(i);
            double[] a = agg.getOrDefault(d, new double[5]);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("date", d.toString());
            m.put("expense", a[0]);
            m.put("calories", (int) a[1]);
            m.put("exerciseMin", (int) a[2]);
            m.put("studyMin", (int) a[3]);
            m.put("count", (int) a[4]);
            list.add(m);
        }
        return list;
    }
}
