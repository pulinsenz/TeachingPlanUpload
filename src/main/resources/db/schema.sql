CREATE DATABASE IF NOT EXISTS teaching_plan DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE teaching_plan;

DROP TABLE IF EXISTS teaching_plan_parse_result;
DROP TABLE IF EXISTS teaching_plan_file;

CREATE TABLE teaching_plan_file (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    original_name VARCHAR(255) NOT NULL COMMENT '原始文件名',
    stored_name   VARCHAR(255) NOT NULL COMMENT '存储文件名',
    file_type     VARCHAR(20)  NOT NULL COMMENT '文件类型：PDF/DOC/DOCX',
    file_size     BIGINT       NOT NULL COMMENT '文件大小（字节）',
    uploader      VARCHAR(100) NOT NULL COMMENT '上传人',
    upload_time   DATETIME     NOT NULL COMMENT '上传时间',
    status        VARCHAR(20)  NOT NULL COMMENT '状态：PENDING/PARSING/SUCCESS/FAILED',
    file_path     VARCHAR(500) NOT NULL COMMENT '本地存储路径',
    deleted       TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_uploader (uploader),
    KEY idx_status (status),
    KEY idx_upload_time (upload_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教案文件表';

CREATE TABLE teaching_plan_parse_result (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    file_id     BIGINT       NOT NULL COMMENT '关联文件 ID',
    title       VARCHAR(255)          DEFAULT NULL COMMENT '教案标题',
    grade       VARCHAR(50)           DEFAULT NULL COMMENT '年级',
    subject     VARCHAR(50)           DEFAULT NULL COMMENT '学科',
    objectives  JSON                  DEFAULT NULL COMMENT '教学目标（3-5 条）',
    keywords    JSON                  DEFAULT NULL COMMENT '关键词（3-5 个）',
    summary     VARCHAR(500)          DEFAULT NULL COMMENT '摘要（100 字内）',
    duration_ms BIGINT                DEFAULT NULL COMMENT '解析耗时（毫秒）',
    model_tag   VARCHAR(50)           DEFAULT NULL COMMENT '模型标识或 mock 标记',
    fail_reason VARCHAR(500)          DEFAULT NULL COMMENT '失败原因',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_file_id (file_id),
    CONSTRAINT fk_parse_file FOREIGN KEY (file_id) REFERENCES teaching_plan_file (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教案 AI 解析结果表';
