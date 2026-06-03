package com.yupi.teachingplanuploadbackend.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

@Component
@ConditionalOnProperty(name = "app.ai.provider", havingValue = "mock", matchIfMissing = true)
public class MockTeachingPlanParser implements TeachingPlanParser {

    private static final List<String> GRADES = Arrays.asList("一年级", "二年级", "三年级", "四年级", "五年级", "六年级", "七年级", "八年级", "九年级");
    private static final List<String> SUBJECTS = Arrays.asList("语文", "数学", "英语", "物理", "化学", "生物", "历史", "地理", "政治");

    @Value("${app.ai.mock-delay-ms:1500}")
    private long mockDelayMs;

    private final Random random = new Random();

    @Override
    public ParseOutput parse(File file, String originalName) throws Exception {
        Thread.sleep(mockDelayMs);

        String baseName = extractBaseName(originalName);
        String grade = GRADES.get(random.nextInt(GRADES.size()));
        String subject = inferSubject(baseName);

        ParseOutput output = new ParseOutput();
        output.setTitle(baseName);
        output.setGrade(grade);
        output.setSubject(subject);
        output.setObjectives(buildObjectives(baseName, grade, subject));
        output.setKeywords(buildKeywords(baseName, subject));
        output.setSummary(buildSummary(baseName, grade, subject));
        output.setModelTag("mock-v1");
        return output;
    }

    private String extractBaseName(String originalName) {
        if (!StringUtils.hasText(originalName)) {
            return "未命名教案";
        }
        int dotIndex = originalName.lastIndexOf('.');
        if (dotIndex > 0) {
            return originalName.substring(0, dotIndex);
        }
        return originalName;
    }

    private String inferSubject(String baseName) {
        for (String subject : SUBJECTS) {
            if (baseName.contains(subject)) {
                return subject;
            }
        }
        return SUBJECTS.get(random.nextInt(SUBJECTS.size()));
    }

    private List<String> buildObjectives(String title, String grade, String subject) {
        return Arrays.asList(
                "理解《" + title + "》的核心知识点与概念框架",
                "能够运用所学" + subject + "知识解决" + grade + "典型例题",
                "培养自主探究与合作交流的学习习惯",
                "建立学科思维，提升分析与表达能力"
        );
    }

    private List<String> buildKeywords(String title, String subject) {
        return Arrays.asList(title, subject, "教学设计", "课堂活动", "学习目标");
    }

    private String buildSummary(String title, String grade, String subject) {
        String summary = "本教案面向" + grade + subject + "，围绕《" + title + "》展开教学，"
                + "通过导入、探究、练习与总结等环节，帮助学生掌握核心知识并提升综合素养。";
        if (summary.length() > 100) {
            return summary.substring(0, 100);
        }
        return summary;
    }
}
