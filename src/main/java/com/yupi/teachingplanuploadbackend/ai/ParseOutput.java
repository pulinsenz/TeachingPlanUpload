package com.yupi.teachingplanuploadbackend.ai;

import lombok.Data;

import java.util.List;

@Data
public class ParseOutput {

    private String title;
    private String grade;
    private String subject;
    private List<String> objectives;
    private List<String> keywords;
    private String summary;
    private String modelTag;
}
