package com.yupi.teachingplanuploadbackend.common;

import lombok.Getter;

@Getter
public enum ErrorCode {

    PARAMS_ERROR(40000, "请求参数错误"),
    NOT_FOUND(40400, "资源不存在"),
    FILE_TYPE_ERROR(40001, "仅支持 PDF、DOC、DOCX 格式"),
    FILE_SIZE_ERROR(40002, "文件大小不能超过 50MB"),
    FILE_EMPTY(40003, "上传文件不能为空"),
    PARSE_IN_PROGRESS(40004, "文件正在解析中，请稍后再试"),
    SYSTEM_ERROR(50000, "系统内部错误");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
