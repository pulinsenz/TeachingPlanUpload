package com.yupi.teachingplanuploadbackend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("teaching_plan_parse_result")
public class TeachingPlanParseResult {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long fileId;

    private String title;

    private String grade;

    private String subject;

    private String objectives;

    private String keywords;

    private String summary;

    private Long durationMs;

    private String modelTag;

    private String failReason;

    private Date createTime;

    private Date updateTime;
}
