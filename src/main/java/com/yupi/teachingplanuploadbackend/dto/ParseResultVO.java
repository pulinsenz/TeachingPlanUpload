package com.yupi.teachingplanuploadbackend.dto;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ParseResultVO {

    private String title;
    private String grade;
    private String subject;
    private List<String> objectives;
    private List<String> keywords;
    private String summary;
    private Long durationMs;
    private String modelTag;
    private String failReason;
    private Date parseTime;
}
