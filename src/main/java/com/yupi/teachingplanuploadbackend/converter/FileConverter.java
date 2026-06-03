package com.yupi.teachingplanuploadbackend.converter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yupi.teachingplanuploadbackend.dto.FileDetailVO;
import com.yupi.teachingplanuploadbackend.dto.FileListItemVO;
import com.yupi.teachingplanuploadbackend.dto.FileUploadVO;
import com.yupi.teachingplanuploadbackend.dto.ParseResultVO;
import com.yupi.teachingplanuploadbackend.entity.TeachingPlanFile;
import com.yupi.teachingplanuploadbackend.entity.TeachingPlanParseResult;
import com.yupi.teachingplanuploadbackend.enums.FileStatusEnum;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;

@Component
public class FileConverter {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public FileUploadVO toUploadVO(TeachingPlanFile file) {
        FileUploadVO vo = new FileUploadVO();
        copyBasicFields(file, vo);
        return vo;
    }

    public FileListItemVO toListItemVO(TeachingPlanFile file) {
        FileListItemVO vo = new FileListItemVO();
        copyBasicFields(file, vo);
        return vo;
    }

    public FileDetailVO toDetailVO(TeachingPlanFile file, TeachingPlanParseResult parseResult) {
        FileDetailVO vo = new FileDetailVO();
        copyBasicFields(file, vo);
        if (parseResult != null) {
            vo.setParseResult(toParseResultVO(parseResult));
        }
        return vo;
    }

    public ParseResultVO toParseResultVO(TeachingPlanParseResult parseResult) {
        ParseResultVO vo = new ParseResultVO();
        vo.setTitle(parseResult.getTitle());
        vo.setGrade(parseResult.getGrade());
        vo.setSubject(parseResult.getSubject());
        vo.setObjectives(readJsonList(parseResult.getObjectives()));
        vo.setKeywords(readJsonList(parseResult.getKeywords()));
        vo.setSummary(parseResult.getSummary());
        vo.setDurationMs(parseResult.getDurationMs());
        vo.setModelTag(parseResult.getModelTag());
        vo.setFailReason(parseResult.getFailReason());
        vo.setParseTime(parseResult.getCreateTime());
        return vo;
    }

    private void copyBasicFields(TeachingPlanFile file, FileUploadVO vo) {
        vo.setId(file.getId());
        vo.setOriginalName(file.getOriginalName());
        vo.setFileType(file.getFileType());
        vo.setFileSize(file.getFileSize());
        vo.setUploader(file.getUploader());
        vo.setUploadTime(file.getUploadTime());
        vo.setStatus(file.getStatus());
        vo.setStatusDesc(getStatusDesc(file.getStatus()));
    }

    private void copyBasicFields(TeachingPlanFile file, FileListItemVO vo) {
        vo.setId(file.getId());
        vo.setOriginalName(file.getOriginalName());
        vo.setFileType(file.getFileType());
        vo.setFileSize(file.getFileSize());
        vo.setUploader(file.getUploader());
        vo.setUploadTime(file.getUploadTime());
        vo.setStatus(file.getStatus());
        vo.setStatusDesc(getStatusDesc(file.getStatus()));
    }

    private void copyBasicFields(TeachingPlanFile file, FileDetailVO vo) {
        vo.setId(file.getId());
        vo.setOriginalName(file.getOriginalName());
        vo.setFileType(file.getFileType());
        vo.setFileSize(file.getFileSize());
        vo.setUploader(file.getUploader());
        vo.setUploadTime(file.getUploadTime());
        vo.setStatus(file.getStatus());
        vo.setStatusDesc(getStatusDesc(file.getStatus()));
    }

    private String getStatusDesc(String status) {
        for (FileStatusEnum value : FileStatusEnum.values()) {
            if (value.getCode().equals(status)) {
                return value.getDesc();
            }
        }
        return status;
    }

    private List<String> readJsonList(String json) {
        if (!StringUtils.hasText(json)) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {
            });
        } catch (JsonProcessingException e) {
            return Collections.emptyList();
        }
    }
}
