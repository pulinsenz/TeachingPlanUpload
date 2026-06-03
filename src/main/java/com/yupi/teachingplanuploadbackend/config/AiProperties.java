package com.yupi.teachingplanuploadbackend.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Data
@Component
@ConfigurationProperties(prefix = "app.ai")
public class AiProperties {

    /**
     * mock | deepseek
     */
    private String provider = "mock";

    private long mockDelayMs = 1500;

    private DeepSeek deepseek = new DeepSeek();

    @Data
    public static class DeepSeek {

        private String apiKey = "";

        private String baseUrl = "https://api.deepseek.com";

        private String model = "deepseek-chat";

        private int maxContentChars = 8000;
    }

    public String getModelTag() {
        if ("deepseek".equalsIgnoreCase(provider)) {
            return deepseek.getModel();
        }
        return "mock-v1";
    }

    public void validateDeepSeekConfig() {
        if (!StringUtils.hasText(deepseek.getApiKey())) {
            throw new IllegalStateException("未配置 DeepSeek API Key，请设置环境变量 DEEPSEEK_API_KEY 或 app.ai.deepseek.api-key");
        }
    }
}
