package com.yupi.teachingplanuploadbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yupi.teachingplanuploadbackend.ai.ParseOutput;
import com.yupi.teachingplanuploadbackend.ai.TeachingPlanParser;
import com.yupi.teachingplanuploadbackend.common.BusinessException;
import com.yupi.teachingplanuploadbackend.common.ErrorCode;
import com.yupi.teachingplanuploadbackend.converter.FileConverter;
import com.yupi.teachingplanuploadbackend.dto.FileDetailVO;
import com.yupi.teachingplanuploadbackend.dto.FileListItemVO;
import com.yupi.teachingplanuploadbackend.dto.FileUploadVO;
import com.yupi.teachingplanuploadbackend.dto.PageResult;
import com.yupi.teachingplanuploadbackend.dto.ParseResultVO;
import com.yupi.teachingplanuploadbackend.entity.TeachingPlanFile;
import com.yupi.teachingplanuploadbackend.entity.TeachingPlanParseResult;
import com.yupi.teachingplanuploadbackend.enums.FileStatusEnum;
import com.yupi.teachingplanuploadbackend.enums.FileTypeEnum;
import com.yupi.teachingplanuploadbackend.mapper.TeachingPlanFileMapper;
import com.yupi.teachingplanuploadbackend.mapper.TeachingPlanParseResultMapper;
import com.yupi.teachingplanuploadbackend.config.UploadPathConfig;
import com.yupi.teachingplanuploadbackend.config.AiProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TeachingPlanFileService {

    private static final long MAX_FILE_SIZE = 50L * 1024 * 1024;

    private final TeachingPlanFileMapper fileMapper;
    private final TeachingPlanParseResultMapper parseResultMapper;
    private final TeachingPlanParser teachingPlanParser;
    private final FileConverter fileConverter;
    private final UploadPathConfig uploadPathConfig;
    private final AiProperties aiProperties;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public TeachingPlanFileService(TeachingPlanFileMapper fileMapper,
                                   TeachingPlanParseResultMapper parseResultMapper,
                                   TeachingPlanParser teachingPlanParser,
                                   FileConverter fileConverter,
                                   UploadPathConfig uploadPathConfig,
                                   AiProperties aiProperties) {
        this.fileMapper = fileMapper;
        this.parseResultMapper = parseResultMapper;
        this.teachingPlanParser = teachingPlanParser;
        this.fileConverter = fileConverter;
        this.uploadPathConfig = uploadPathConfig;
        this.aiProperties = aiProperties;
    }

    @Transactional(rollbackFor = Exception.class)
    public FileUploadVO upload(MultipartFile file, String uploader) {
        validateUploadParams(file, uploader);

        FileTypeEnum fileType = FileTypeEnum.fromFilename(file.getOriginalFilename());
        String storedName = UUID.randomUUID().toString().replace("-", "") + "." + fileType.getExtension();
        String dateDir = new SimpleDateFormat("yyyyMMdd").format(new Date());
        Path targetDir = uploadPathConfig.getUploadBaseDir().resolve(dateDir);

        try {
            Files.createDirectories(targetDir);
            Path targetPath = targetDir.resolve(storedName).toAbsolutePath().normalize();
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            TeachingPlanFile entity = new TeachingPlanFile();
            entity.setOriginalName(file.getOriginalFilename());
            entity.setStoredName(storedName);
            entity.setFileType(fileType.getType());
            entity.setFileSize(file.getSize());
            entity.setUploader(uploader.trim());
            entity.setUploadTime(new Date());
            entity.setStatus(FileStatusEnum.PENDING.getCode());
            entity.setFilePath(targetPath.toString());
            fileMapper.insert(entity);

            return fileConverter.toUploadVO(entity);
        } catch (IOException e) {
            log.error("文件保存失败", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "文件保存失败");
        }
    }

    public PageResult<FileListItemVO> listFiles(long page, long size, String status, String uploader) {
        if (page < 1) {
            page = 1;
        }
        if (size < 1 || size > 100) {
            size = 10;
        }

        LambdaQueryWrapper<TeachingPlanFile> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) {
            wrapper.eq(TeachingPlanFile::getStatus, status.trim());
        }
        if (StringUtils.hasText(uploader)) {
            wrapper.eq(TeachingPlanFile::getUploader, uploader.trim());
        }
        wrapper.orderByDesc(TeachingPlanFile::getUploadTime);

        Page<TeachingPlanFile> pageResult = fileMapper.selectPage(new Page<>(page, size), wrapper);
        List<FileListItemVO> records = pageResult.getRecords().stream()
                .map(fileConverter::toListItemVO)
                .collect(Collectors.toList());
        return new PageResult<>(pageResult.getTotal(), page, size, records);
    }

    public FileDetailVO getDetail(Long id) {
        TeachingPlanFile file = getFileOrThrow(id);
        TeachingPlanParseResult parseResult = parseResultMapper.selectOne(
                new LambdaQueryWrapper<TeachingPlanParseResult>()
                        .eq(TeachingPlanParseResult::getFileId, id)
        );
        return fileConverter.toDetailVO(file, parseResult);
    }

    @Transactional(rollbackFor = Exception.class)
    public ParseResultVO parseFile(Long id) {
        TeachingPlanFile file = getFileOrThrow(id);
        if (FileStatusEnum.PARSING.getCode().equals(file.getStatus())) {
            throw new BusinessException(ErrorCode.PARSE_IN_PROGRESS);
        }

        file.setStatus(FileStatusEnum.PARSING.getCode());
        fileMapper.updateById(file);

        long start = System.currentTimeMillis();
        File localFile = new File(file.getFilePath());
        if (!localFile.exists()) {
            return handleParseFailure(file, "本地文件不存在", start);
        }

        try {
            ParseOutput output = teachingPlanParser.parse(localFile, file.getOriginalName());
            long durationMs = System.currentTimeMillis() - start;

            TeachingPlanParseResult parseResult = parseResultMapper.selectOne(
                    new LambdaQueryWrapper<TeachingPlanParseResult>()
                            .eq(TeachingPlanParseResult::getFileId, id)
            );
            if (parseResult == null) {
                parseResult = new TeachingPlanParseResult();
                parseResult.setFileId(id);
            }
            parseResult.setTitle(output.getTitle());
            parseResult.setGrade(output.getGrade());
            parseResult.setSubject(output.getSubject());
            parseResult.setObjectives(objectMapper.writeValueAsString(output.getObjectives()));
            parseResult.setKeywords(objectMapper.writeValueAsString(output.getKeywords()));
            parseResult.setSummary(output.getSummary());
            parseResult.setDurationMs(durationMs);
            parseResult.setModelTag(output.getModelTag());
            parseResult.setFailReason(null);

            if (parseResult.getId() == null) {
                parseResultMapper.insert(parseResult);
            } else {
                parseResultMapper.updateById(parseResult);
            }

            file.setStatus(FileStatusEnum.SUCCESS.getCode());
            fileMapper.updateById(file);
            return fileConverter.toParseResultVO(parseResult);
        } catch (Exception e) {
            log.error("解析失败, fileId={}", id, e);
            return handleParseFailure(file, e.getMessage(), start);
        }
    }

    private ParseResultVO handleParseFailure(TeachingPlanFile file, String reason, long start) {
        long durationMs = System.currentTimeMillis() - start;
        TeachingPlanParseResult parseResult = parseResultMapper.selectOne(
                new LambdaQueryWrapper<TeachingPlanParseResult>()
                        .eq(TeachingPlanParseResult::getFileId, file.getId())
        );
        if (parseResult == null) {
            parseResult = new TeachingPlanParseResult();
            parseResult.setFileId(file.getId());
        }
        parseResult.setDurationMs(durationMs);
        parseResult.setModelTag(aiProperties.getModelTag());
        parseResult.setFailReason(reason);

        if (parseResult.getId() == null) {
            parseResultMapper.insert(parseResult);
        } else {
            parseResultMapper.updateById(parseResult);
        }

        file.setStatus(FileStatusEnum.FAILED.getCode());
        fileMapper.updateById(file);
        return fileConverter.toParseResultVO(parseResult);
    }

    private TeachingPlanFile getFileOrThrow(Long id) {
        TeachingPlanFile file = fileMapper.selectById(id);
        if (file == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "文件不存在");
        }
        return file;
    }

    private void validateUploadParams(MultipartFile file, String uploader) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.FILE_EMPTY);
        }
        if (!StringUtils.hasText(uploader)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "上传人不能为空");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException(ErrorCode.FILE_SIZE_ERROR);
        }
        FileTypeEnum.fromFilename(file.getOriginalFilename());
    }
}
