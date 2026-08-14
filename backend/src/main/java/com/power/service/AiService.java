package com.power.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class AiService {

    private static final Logger log = LoggerFactory.getLogger(AiService.class);

    @Value("${ai.qwen.api-key}")
    private String apiKey;

    @Value("${ai.qwen.base-url}")
    private String baseUrl;

    @Value("${ai.qwen.model}")
    private String model;

    private final RestTemplate restTemplate;

    public AiService() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(15000);  // 连接超时15秒
        factory.setReadTimeout(60000);     // 读取超时60秒
        this.restTemplate = new RestTemplate(factory);
    }

    private static final String SYSTEM_PROMPT = "你是一个电力市场分析专家。请根据提供的预测数据，给出专业的分析建议，包括：\n" +
            "1. 预测结果总体评估\n" +
            "2. 数据趋势分析\n" +
            "3. 风险提示与预警\n" +
            "4. 调度优化建议\n" +
            "请用简洁专业的中文回答，控制在300字以内。";

    /**
     * 调用千问大模型获取AI建议
     */
    public String getAiSuggestion(Map<String, Object> predictionData) {
        try {
            String userContent = buildUserPrompt(predictionData);

            JSONObject requestBody = new JSONObject();
            requestBody.put("model", model);
            requestBody.put("temperature", 0.1);
            requestBody.put("max_tokens", 300);

            JSONArray messages = new JSONArray();
            JSONObject systemMsg = new JSONObject();
            systemMsg.put("role", "system");
            systemMsg.put("content", SYSTEM_PROMPT);
            messages.add(systemMsg);

            JSONObject userMsg = new JSONObject();
            userMsg.put("role", "user");
            userMsg.put("content", userContent);
            messages.add(userMsg);

            requestBody.put("messages", messages);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<String> entity = new HttpEntity<>(requestBody.toJSONString(), headers);

            String url = baseUrl + "/chat/completions";
            log.debug("调用千问API: {}", url);

            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject result = JSON.parseObject(response.getBody());
                JSONArray choices = result.getJSONArray("choices");
                if (choices != null && !choices.isEmpty()) {
                    return choices.getJSONObject(0)
                            .getJSONObject("message")
                            .getString("content")
                            .trim();
                }
            }

            return "AI分析服务暂时无法响应，请稍后重试。";
        } catch (Exception e) {
            log.error("千问API调用失败: {}", e.getMessage());
            String errorMsg = e.getMessage();
            if (errorMsg != null && (errorMsg.contains("Arrearage") || errorMsg.toLowerCase().contains("overdue"))) {
                return "[账户欠费] 请检查千问API账户余额。";
            }
            return "AI分析服务异常: " + (errorMsg != null ? errorMsg.substring(0, Math.min(errorMsg.length(), 50)) : "未知错误");
        }
    }

    private String buildUserPrompt(Map<String, Object> data) {
        StringBuilder sb = new StringBuilder();
        sb.append("预测模型: ").append(data.getOrDefault("modelType", "未知")).append("\n");
        sb.append("预测类型: ").append(data.getOrDefault("predictionType", "未知")).append("\n");
        sb.append("区域: ").append(data.getOrDefault("region", "未知")).append("\n");
        sb.append("预测时长: ").append(data.getOrDefault("hours", "未知")).append("小时\n");
        sb.append("预测准确率: ").append(data.getOrDefault("accuracy", "未知")).append("%\n");
        sb.append("平均误差率: ").append(data.getOrDefault("avgError", "未知")).append("%\n");
        sb.append("MAE: ").append(data.getOrDefault("avgMae", "未知")).append("\n");
        sb.append("RMSE: ").append(data.getOrDefault("avgRmse", "未知")).append("\n");

        // 截取部分预测数据点
        Object predictions = data.get("predictions");
        if (predictions instanceof java.util.List) {
            java.util.List<?> list = (java.util.List<?>) predictions;
            int limit = Math.min(list.size(), 6);
            sb.append("部分预测数据点:\n");
            for (int i = 0; i < limit; i++) {
                sb.append("  ").append(list.get(i)).append("\n");
            }
        }

        // 限制长度
        String prompt = sb.toString();
        return prompt.length() > 800 ? prompt.substring(0, 800) : prompt;
    }
}
