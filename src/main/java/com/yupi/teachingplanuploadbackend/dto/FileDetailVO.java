package com.yupi.teachingplanuploadbackend.dto;

import lombok.Data;

import java.util.Date;

@Data
public class FileDetailVO {

    private Long id;
    private String originalName;
    private String fileType;
    private Long fileSize;
    private String uploader;
    private Date uploadTime;
    private String status;
    private String statusDesc;
    private ParseResultVO parseResult;
}
