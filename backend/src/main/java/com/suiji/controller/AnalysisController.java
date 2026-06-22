package com.suiji.controller;

import com.suiji.service.AnalysisService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * AI 分析接口。
 */
@RestController
@RequestMapping("/api/analysis")
@CrossOrigin
public class AnalysisController {

    private final AnalysisService analysisService;

    public AnalysisController(AnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    /** 健康分析（最近 7 天摄入/消耗）。 */
    @GetMapping("/health")
    public Map<String, String> health(
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId) {
        return Map.of("analysis", analysisService.analyzeHealth(userId));
    }
}
