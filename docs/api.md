# 接口说明

Base URL: `http://localhost:8080`

统一响应格式：

```json
{
  "code": 0,
  "message": "success",
  "data": {}
}
```

`code != 0` 表示失败，`message` 为错误描述。

---

## 1. 上传教案文件

**POST** `/api/files/upload`

Content-Type: `multipart/form-data`

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| file | File | 是 | PDF/DOC/DOCX，最大 50MB |
| uploader | String | 是 | 上传人 |

**成功响应示例：**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "id": 1,
    "originalName": "三年级数学-分数的认识.pdf",
    "fileType": "PDF",
    "fileSize": 102400,
    "uploader": "张老师",
    "uploadTime": "2026-06-03T10:00:00.000+00:00",
    "status": "PENDING",
    "statusDesc": "待解析"
  }
}
```

**常见错误：**

| code | 说明 |
|------|------|
| 40001 | 文件类型不支持 |
| 40002 | 文件超过 50MB |
| 40003 | 文件为空 |

---

## 2. 文件列表

**GET** `/api/files`

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| page | long | 否 | 1 | 页码 |
| size | long | 否 | 10 | 每页条数（最大 100） |
| status | String | 否 | - | 按状态筛选：PENDING/PARSING/SUCCESS/FAILED |
| uploader | String | 否 | - | 按上传人筛选 |

**成功响应示例：**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "total": 1,
    "page": 1,
    "size": 10,
    "records": [
      {
        "id": 1,
        "originalName": "三年级数学-分数的认识.pdf",
        "fileType": "PDF",
        "fileSize": 102400,
        "uploader": "张老师",
        "uploadTime": "2026-06-03T10:00:00.000+00:00",
        "status": "PENDING",
        "statusDesc": "待解析"
      }
    ]
  }
}
```

---

## 3. 文件详情

**GET** `/api/files/{id}`

**成功响应示例：**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "id": 1,
    "originalName": "三年级数学-分数的认识.pdf",
    "fileType": "PDF",
    "fileSize": 102400,
    "uploader": "张老师",
    "uploadTime": "2026-06-03T10:00:00.000+00:00",
    "status": "SUCCESS",
    "statusDesc": "解析成功",
    "parseResult": {
      "title": "三年级数学-分数的认识",
      "grade": "三年级",
      "subject": "数学",
      "objectives": ["...", "...", "...", "..."],
      "keywords": ["...", "...", "...", "...", "..."],
      "summary": "本教案面向三年级数学...",
      "durationMs": 1502,
      "modelTag": "mock-v1",
      "failReason": null,
      "parseTime": "2026-06-03T10:01:00.000+00:00"
    }
  }
}
```

未解析时 `parseResult` 为 `null`。

---

## 4. 触发 AI 解析

**POST** `/api/files/{id}/parse`

对已上传文件同步执行 Mock 解析，返回解析结果。

**成功响应示例：**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "title": "三年级数学-分数的认识",
    "grade": "三年级",
    "subject": "数学",
    "objectives": ["理解《...》的核心知识点与概念框架", "..."],
    "keywords": ["三年级数学-分数的认识", "数学", "教学设计", "课堂活动", "学习目标"],
    "summary": "本教案面向三年级数学，围绕《三年级数学-分数的认识》展开教学...",
    "durationMs": 1502,
    "modelTag": "mock-v1",
    "failReason": null,
    "parseTime": "2026-06-03T10:01:00.000+00:00"
  }
}
```

**解析失败时** `failReason` 有值，文件状态变为 `FAILED`。

**常见错误：**

| code | 说明 |
|------|------|
| 40400 | 文件不存在 |
| 40004 | 文件正在解析中 |

---

## 状态说明

| status | 含义 |
|--------|------|
| PENDING | 待解析 |
| PARSING | 解析中 |
| SUCCESS | 解析成功 |
| FAILED | 解析失败 |
