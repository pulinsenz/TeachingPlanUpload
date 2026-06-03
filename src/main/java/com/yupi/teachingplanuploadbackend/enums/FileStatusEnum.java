package com.yupi.teachingplanuploadbackend.enums;

import lombok.Getter;

@Getter
public enum FileStatusEnum {

    PENDING("PENDING", "待解析"),
    PARSING("PARSING", "解析中"),
    SUCCESS("SUCCESS", "解析成功"),
    FAILED("FAILED", "解析失败");

    private final String code;
    private final String desc;

    FileStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
