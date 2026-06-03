package com.yupi.teachingplanuploadbackend.enums;

import com.yupi.teachingplanuploadbackend.common.BusinessException;
import com.yupi.teachingplanuploadbackend.common.ErrorCode;
import lombok.Getter;
import org.springframework.util.StringUtils;

@Getter
public enum FileTypeEnum {

    PDF("PDF", "pdf"),
    DOC("DOC", "doc"),
    DOCX("DOCX", "docx");

    private final String type;
    private final String extension;

    FileTypeEnum(String type, String extension) {
        this.type = type;
        this.extension = extension;
    }

    public static FileTypeEnum fromFilename(String filename) {
        if (!StringUtils.hasText(filename) || !filename.contains(".")) {
            throw new BusinessException(ErrorCode.FILE_TYPE_ERROR);
        }
        String ext = filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
        for (FileTypeEnum fileType : values()) {
            if (fileType.extension.equals(ext)) {
                return fileType;
            }
        }
        throw new BusinessException(ErrorCode.FILE_TYPE_ERROR);
    }
}
