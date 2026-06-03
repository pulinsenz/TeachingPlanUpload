package com.yupi.teachingplanuploadbackend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("teaching_plan_file")
public class TeachingPlanFile {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String originalName;

    private String storedName;

    private String fileType;

    private Long fileSize;

    private String uploader;

    private Date uploadTime;

    private String status;

    private String filePath;

    @TableLogic
    private Integer deleted;

    private Date createTime;

    private Date updateTime;
}
