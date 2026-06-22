package com.suiji.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * 大模型调用客户端（OpenAI 兼容协议，支持 通义千问 / 豆包 等）。
 * 解析、分析等功能都复用这里的 chat 方法。
 */
@Component
public class LlmClient {

    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    @Value("${llm.api-key:}")
    private String apiKey;
    @Value("${llm.base-url}")
    private String baseUrl;
    @Value("${llm.model}")
    private String model;

    /**
     * 发起一次对话补全。
     * @param systemPrompt 系统提示词
     * @param userText     用户内容
     * @param forceJson    是否强制 JSON 输出（response_format）
     * @return assistant 文本内容
     */
    public String chat(String systemPrompt, String userText, boolean forceJson) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("未配置大模型 API Key，请设置环境变量 LLM_API_KEY");
        }
        try {
            ObjectNode body = mapper.createObjectNode();
            body.put("model", model);
            body.put("temperature", forceJson ? 0 : 0.7);
            if (forceJson) {
                body.putObject("response_format").put("type", "json_object");
            }
            ArrayNode messages = body.putArray("messages");
            ObjectNode sys = messages.addObject();
            sys.put("role", "system");
            sys.put("content", systemPrompt);
            ObjectNode usr = messages.addObject();
            usr.put("role", "user");
            usr.put("content", userText);

            String url = baseUrl.replaceAll("/+$", "") + "/chat/completions";
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(60))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(
                            mapper.writeValueAsString(body), StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> resp = http.send(req,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

            if (resp.statusCode() / 100 != 2) {
                throw new RuntimeException("大模型接口返回 " + resp.statusCode() + ": " + resp.body());
            }
            JsonNode root = mapper.readTree(resp.body());
            JsonNode content = root.path("choices").path(0).path("message").path("content");
            if (content.isMissingNode()) {
                throw new RuntimeException("大模型响应缺少 content 字段: " + resp.body());
            }
            return content.asText();
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("调用大模型失败: " + e.getMessage(), e);
        }
    }
}
