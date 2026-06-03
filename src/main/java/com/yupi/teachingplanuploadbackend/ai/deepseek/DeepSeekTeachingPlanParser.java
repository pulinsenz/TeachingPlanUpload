package com.yupi.teachingplanuploadbackend.ai.deepseek;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yupi.teachingplanuploadbackend.ai.DocumentTextExtractor;
import com.yupi.teachingplanuploadbackend.ai.ParseOutput;
import com.yupi.teachingplanuploadbackend.ai.TeachingPlanParser;
import com.yupi.teachingplanuploadbackend.config.AiProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@ConditionalOnProperty(name = "app.ai.provider", havingValue = "deepseek")
public class DeepSeekTeachingPlanParser implements TeachingPlanParser {

    private static final String SYSTEM_PROMPT =
            "你是教案分析助手。请根据用户提供的教案文本，提取结构化信息。"
                    + "必须严格返回 JSON，不要输出 Markdown 代码块或其它说明文字。"
                    + "JSON 字段：title(字符串)、grade(字符串)、subject(字符串)、"
                    + "objectives(字符串数组，3到5条)、keywords(字符串数组，3到5个)、summary(字符串，100字以内)。";

    private static final Pattern JSON_BLOCK_PATTERN =
            Pattern.compile("```(?:json)?\\s*([\\s\\S]*?)```", Pattern.CASE_INSENSITIVE);

    private final DocumentTextExtractor documentTextExtractor;
    private final DeepSeekApiClient deepSeekApiClient;
    private final AiProperties aiProperties;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public DeepSeekTeachingPlanParser(DocumentTextExtractor documentTextExtractor,
                                      DeepSeekApiClient deepSeekApiClient,
                                      AiProperties aiProperties) {
        this.documentTextExtractor = documentTextExtractor;
        this.deepSeekApiClient = deepSeekApiClient;
        this.aiProperties = aiProperties;
    }

    @Override
    public ParseOutput parse(File file, String originalName) throws Exception {
        String content = documentTextExtractor.extract(file, originalName);
        if (!StringUtils.hasText(content)) {
            content = "文件名：" + originalName;
        }
        content = truncate(content, aiProperties.getDeepseek().getMaxContentChars());

        String userPrompt = "请分析以下教案内容：\n\n" + content;
        String rawResponse = deepSeekApiClient.chat(SYSTEM_PROMPT, userPrompt);
        DeepSeekParseJson json = objectMapper.readValue(extractJson(rawResponse), DeepSeekParseJson.class);

        ParseOutput output = new ParseOutput();
        output.setTitle(json.getTitle());
        output.setGrade(json.getGrade());
        output.setSubject(json.getSubject());
        output.setObjectives(normalizeList(json.getObjectives(), 3, 5));
        output.setKeywords(normalizeList(json.getKeywords(), 3, 5));
        output.setSummary(truncateSummary(json.getSummary()));
        output.setModelTag(aiProperties.getModelTag());
        return output;
    }

    private String extractJson(String rawResponse) {
        Matcher matcher = JSON_BLOCK_PATTERN.matcher(rawResponse);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return rawResponse.trim();
    }

    private List<String> normalizeList(List<String> values, int minSize, int maxSize) {
        List<String> result = new ArrayList<String>();
        if (values != null) {
            for (String value : values) {
                if (StringUtils.hasText(value)) {
                    result.add(value.trim());
                }
            }
        }
        while (result.size() < minSize) {
            result.add("待补充教学目标");
        }
        if (result.size() > maxSize) {
            return new ArrayList<String>(result.subList(0, maxSize));
        }
        return result;
    }

    private String truncateSummary(String summary) {
        if (!StringUtils.hasText(summary)) {
            return "暂无摘要";
        }
        summary = summary.trim();
        if (summary.length() > 100) {
            return summary.substring(0, 100);
        }
        return summary;
    }

    private String truncate(String text, int maxChars) {
        if (text.length() <= maxChars) {
            return text;
        }
        return text.substring(0, maxChars);
    }

    public static class DeepSeekParseJson {
        private String title;
        private String grade;
        private String subject;
        private List<String> objectives;
        private List<String> keywords;
        private String summary;

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getGrade() {
            return grade;
        }

        public void setGrade(String grade) {
            this.grade = grade;
        }

        public String getSubject() {
            return subject;
        }

        public void setSubject(String subject) {
            this.subject = subject;
        }

        public List<String> getObjectives() {
            return objectives;
        }

        public void setObjectives(List<String> objectives) {
            this.objectives = objectives;
        }

        public List<String> getKeywords() {
            return keywords;
        }

        public void setKeywords(List<String> keywords) {
            this.keywords = keywords;
        }

        public String getSummary() {
            return summary;
        }

        public void setSummary(String summary) {
            this.summary = summary;
        }
    }
}
