package com.yupi.teachingplanuploadbackend.ai.deepseek;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.yupi.teachingplanuploadbackend.config.AiProperties;
import lombok.Data;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@ConditionalOnProperty(name = "app.ai.provider", havingValue = "deepseek")
public class DeepSeekApiClient {

    private final AiProperties aiProperties;
    private final RestTemplate restTemplate;

    public DeepSeekApiClient(AiProperties aiProperties, RestTemplate restTemplate) {
        this.aiProperties = aiProperties;
        this.restTemplate = restTemplate;
    }

    public String chat(String systemPrompt, String userPrompt) {
        aiProperties.validateDeepSeekConfig();

        AiProperties.DeepSeek config = aiProperties.getDeepseek();
        String url = config.getBaseUrl();
        if (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        url = url + "/chat/completions";

        Map<String, Object> body = new HashMap<String, Object>();
        body.put("model", config.getModel());
        body.put("temperature", 0.2);
        body.put("messages", buildMessages(systemPrompt, userPrompt));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(config.getApiKey());

        HttpEntity<Map<String, Object>> entity = new HttpEntity<Map<String, Object>>(body, headers);
        ResponseEntity<ChatCompletionResponse> response = restTemplate.postForEntity(
                url, entity, ChatCompletionResponse.class);

        ChatCompletionResponse responseBody = response.getBody();
        if (responseBody == null || responseBody.getChoices() == null || responseBody.getChoices().isEmpty()) {
            throw new IllegalStateException("DeepSeek 返回为空");
        }
        Message message = responseBody.getChoices().get(0).getMessage();
        if (message == null || message.getContent() == null) {
            throw new IllegalStateException("DeepSeek 未返回有效内容");
        }
        return message.getContent().trim();
    }

    private List<Map<String, String>> buildMessages(String systemPrompt, String userPrompt) {
        Map<String, String> systemMessage = new HashMap<String, String>();
        systemMessage.put("role", "system");
        systemMessage.put("content", systemPrompt);

        Map<String, String> userMessage = new HashMap<String, String>();
        userMessage.put("role", "user");
        userMessage.put("content", userPrompt);

        return java.util.Arrays.asList(systemMessage, userMessage);
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ChatCompletionResponse {
        private List<Choice> choices;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Choice {
        private Message message;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Message {
        private String content;
    }
}
