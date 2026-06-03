# Knife4j 自测说明

本项目已集成 **Knife4j**（Swagger 增强 UI），可在浏览器中查看接口文档并**在线调试**，无需 Postman。

---

## 一、前置准备

| 项目 | 说明 |
|------|------|
| 浏览器 | Chrome / Edge 等现代浏览器 |
| MySQL | 已执行 `src/main/resources/db/schema.sql` |
| 后端服务 | 已启动：`mvn spring-boot:run` |

---

## 二、打开文档页

服务启动后，浏览器访问：

```
http://localhost:8080/doc.html
```

若端口有改动，请替换为 `application.yml` 中 `server.port` 的实际值。

**页面说明：**

- 左侧：接口分组「教案文件管理」，共 **4 个接口**
- 右侧：接口详情、参数说明、在线调试

Swagger 原生页（备用）：`http://localhost:8080/swagger-ui.html`

---

## 三、自测流程（推荐顺序）

> 每步点击 **「调试」** → 填参数 → **「发送」**，在下方查看响应 JSON。

### 步骤 1：上传教案文件

1. 展开 **「上传教案文件（PDF/DOC/DOCX，最大 50MB）」**
2. 点击 **「调试」**
3. 填写参数：

| 参数 | 填写方式 |
|------|----------|
| `file` | 点击选择文件，选本地 `.pdf` / `.doc` / `.docx` |
| `uploader` | 输入 `张老师` |

4. 点击 **「发送」**

**预期响应：**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "id": 1,
    "status": "PENDING",
    "fileType": "PDF",
    ...
  }
}
```

**记下 `data.id`**，后续步骤使用（例如 `1`）。

**检查点：**

- [ ] `code = 0`
- [ ] `status = "PENDING"`
- [ ] 项目 `uploads/` 目录出现新文件

---

### 步骤 2：分页查询文件列表

1. 展开 **「分页查询文件列表」**
2. 点击 **「调试」**
3. 参数可保持默认：`page=1`，`size=10`
4. 点击 **「发送」**

**预期：** `data.records` 中包含步骤 1 上传的文件。

**可选：** 在 `uploader` 填 `张老师` 再发送，验证筛选。

**检查点：**

- [ ] `total >= 1`
- [ ] 列表字段完整（文件名、类型、大小、上传人、状态）

---

### 步骤 3：查询文件详情（解析前）

1. 展开 **「查询文件详情及解析结果」**
2. 点击 **「调试」**
3. `id` 填步骤 1 返回的文件 ID（如 `1`）
4. 点击 **「发送」**

**预期：**

- `data.status = "PENDING"`
- `data.parseResult = null`

**检查点：**

- [ ] 未解析时 `parseResult` 为空

---

### 步骤 4：触发 AI 解析

1. 展开 **「触发 AI 解析（Mock）」**
2. 点击 **「调试」**
3. `id` 填同一文件 ID
4. 点击 **「发送」**（约等待 1.5 秒）

**预期：**

```json
{
  "code": 0,
  "data": {
    "title": "...",
    "grade": "...",
    "subject": "...",
    "objectives": ["...", "...", "...", "..."],
    "keywords": ["...", "...", "...", "...", "..."],
    "summary": "...",
    "durationMs": 1500,
    "modelTag": "mock-v1",
    "failReason": null
  }
}
```

**检查点：**

- [ ] `objectives` 3~5 条
- [ ] `keywords` 3~5 个
- [ ] `summary` 长度 ≤ 100
- [ ] `modelTag = "mock-v1"`

---

### 步骤 5：再次查询详情（解析后）

重复 **步骤 3**。

**预期：**

- `data.status = "SUCCESS"`
- `data.parseResult` 有完整解析结果

**检查点：**

- [ ] 详情中同时展示文件信息与解析结果

---

## 四、失败场景自测

### 用例 A：上传不支持类型

1. **上传教案文件** 接口
2. `file` 选择 `.txt` 文件
3. `uploader` 填 `张老师`

**预期：** `code = 40001`，提示仅支持 PDF/DOC/DOCX。

---

### 用例 B：文件不存在

1. **查询文件详情** 接口
2. `id` 填 `99999`

**预期：** `code = 40400`，`message = "文件不存在"`。

---

### 用例 C：解析失败（可选）

1. 停止后端，删除 `uploads/` 下该文件对应的物理文件
2. 重启后端
3. 对同一 `id` 调用 **触发 AI 解析**

**预期：**

- `code = 0`
- `data.failReason` 含「本地文件不存在」
- 再查详情，`status = "FAILED"`

---

### 用例 D：重复解析

对已成功解析的文件再次 **触发 AI 解析**。

**预期：** 仍返回 `code = 0`，结果可覆盖更新。

---

## 五、完整自测清单

- [ ] 能打开 `http://localhost:8080/doc.html`
- [ ] 左侧可见 4 个接口
- [ ] 上传 PDF 成功
- [ ] 上传 TXT 失败（40001）
- [ ] 列表分页正常
- [ ] 解析前详情 `parseResult` 为空
- [ ] AI 解析返回完整字段
- [ ] 解析后详情 `status = SUCCESS`
- [ ] 不存在 id 返回 40400

---

## 六、常见问题

| 现象 | 可能原因 | 处理 |
|------|----------|------|
| 404 打不开 doc.html | 服务未启动或 Knife4j 未加载 | 确认 `mvn spring-boot:run` 无报错 |
| 接口列表为空 | Controller 包路径不对 | 检查 `Knife4jConfig` 扫描包名 |
| 上传后 500 | 数据库未建表 | 执行 `schema.sql` |
| Spring Boot 2.6 文档空白 | 路径匹配策略冲突 | 已配置 `ant_path_matcher`，重启服务 |
| 调试无 file 选项 | 未点「调试」或未展开 multipart | 确认在调试面板中选择文件 |



