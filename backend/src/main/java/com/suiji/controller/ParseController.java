package com.suiji.controller;

import com.suiji.dto.ParseRequest;
import com.suiji.entity.Record;
import com.suiji.service.ParseService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 核心接口：自然语言解析并入库。
 * 用户身份通过请求头 X-User-Id 传递（课程项目简化版鉴权）。
 */
@RestController
@RequestMapping("/api/parse")
@CrossOrigin
public class ParseController {

    private final ParseService parseService;

    public ParseController(ParseService parseService) {
        this.parseService = parseService;
    }

    @PostMapping
    public List<Record> parse(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId,
                              @RequestBody ParseRequest req) {
        return parseService.parseAndSave(userId, req.getText());
    }
}
