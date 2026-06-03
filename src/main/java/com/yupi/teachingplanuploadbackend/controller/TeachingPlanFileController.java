package com.yupi.teachingplanuploadbackend.controller;

import com.yupi.teachingplanuploadbackend.common.Result;
import com.yupi.teachingplanuploadbackend.dto.FileDetailVO;
import com.yupi.teachingplanuploadbackend.dto.FileListItemVO;
import com.yupi.teachingplanuploadbackend.dto.FileUploadVO;
import com.yupi.teachingplanuploadbackend.dto.PageResult;
import com.yupi.teachingplanuploadbackend.dto.ParseResultVO;
import com.yupi.teachingplanuploadbackend.service.TeachingPlanFileService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Api(tags = "教案文件管理")
@RestController
@RequestMapping("/api/files")
public class TeachingPlanFileController {

    private final TeachingPlanFileService teachingPlanFileService;

    public TeachingPlanFileController(TeachingPlanFileService teachingPlanFileService) {
        this.teachingPlanFileService = teachingPlanFileService;
    }

    @ApiOperation("上传教案文件（PDF/DOC/DOCX，最大 50MB）")
    @PostMapping("/upload")
    public Result<FileUploadVO> upload(
            @ApiParam(value = "教案文件", required = true) @RequestParam("file") MultipartFile file,
            @ApiParam(value = "上传人", required = true, example = "张老师") @RequestParam("uploader") String uploader) {
        return Result.success(teachingPlanFileService.upload(file, uploader));
    }

    @ApiOperation("分页查询文件列表")
    @GetMapping
    public Result<PageResult<FileListItemVO>> listFiles(
            @ApiParam(value = "页码", example = "1") @RequestParam(defaultValue = "1") long page,
            @ApiParam(value = "每页条数", example = "10") @RequestParam(defaultValue = "10") long size,
            @ApiParam(value = "状态筛选：PENDING/PARSING/SUCCESS/FAILED") @RequestParam(required = false) String status,
            @ApiParam(value = "上传人筛选") @RequestParam(required = false) String uploader) {
        return Result.success(teachingPlanFileService.listFiles(page, size, status, uploader));
    }

    @ApiOperation("查询文件详情及解析结果")
    @GetMapping("/{id}")
    public Result<FileDetailVO> getDetail(
            @ApiParam(value = "文件 ID", required = true, example = "1") @PathVariable Long id) {
        return Result.success(teachingPlanFileService.getDetail(id));
    }

    @ApiOperation("触发 AI 解析（Mock）")
    @PostMapping("/{id}/parse")
    public Result<ParseResultVO> parse(
            @ApiParam(value = "文件 ID", required = true, example = "1") @PathVariable Long id) {
        return Result.success(teachingPlanFileService.parseFile(id));
    }
}
