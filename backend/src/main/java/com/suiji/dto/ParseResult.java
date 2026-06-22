package com.suiji.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

/** 大模型返回的顶层结构，以及 /api/parse 的响应体 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ParseResult {
    public List<ParsedRecord> records;

    public ParseResult() {}
    public ParseResult(List<ParsedRecord> records) { this.records = records; }
}
