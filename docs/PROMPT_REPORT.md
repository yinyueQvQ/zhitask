# Prompt 工程迭代报告

## 项目 AI 能力

1. **任务智能拆解**（`TASK_DECOMPOSE`）
2. **优先级建议**（`PRIORITY_SUGGEST`）
3. **生产力分析对话**（`PRODUCTIVITY_ANALYSIS`）

所有 Prompt 存于数据库表 `prompt_templates`，通过 `PromptTemplateService.renderUserPrompt()` 注入变量。

---

## 迭代 1：任务拆解（初版）

**System Prompt：**
> 你是项目管理助手，请把用户需求拆成子任务列表。

**问题：**
- 输出夹杂 Markdown 说明，无法直接 `JSON.parse`
- 子任务数量不稳定（有时 2 条，有时 10 条）

---

## 迭代 2：强制 JSON 结构（当前版）

**System Prompt 要点：**
- 明确要求 **纯 JSON 数组**，禁止 Markdown 代码块
- 字段约束：`title`, `description`, `priority`（枚举）, `dueDate`（ISO 日期）
- 基于 `{{startDate}}` 推算截止日期

**User Prompt 模板：**
```
用户需求：{{requirement}}
计划开始日期：{{startDate}}
请拆解为 4-6 个子任务。
```

**效果：** 后端可稳定解析并批量写入 `tasks` 表，父任务 + 子任务关联 `parent_id`。

---

## 迭代 3：优先级建议

**策略：** 输入任务标题、描述、截止日期、状态，要求 **150 字以内** 中文建议。

**迭代原因：** 初版回复过长且重复“根据您提供的信息”等套话，缩短后更适合 UI 气泡展示。

---

## 迭代 4：生产力教练对话

**策略：**
- System 限定为“生产力教练”，必须结合 `{{stats}}` 统计，禁止编造任务名
- 要求 Markdown 输出（前端 `marked` + `DOMPurify` 渲染）
- 配合 **SSE 流式** 提升体验

**Mock 模式：** 无 API Key 时返回含完成率、亮点、改进建议的模板化周报，保证答辩可演示。

---

## 变量一览

| 模板类型 | 变量 |
|----------|------|
| TASK_DECOMPOSE | `requirement`, `startDate` |
| PRIORITY_SUGGEST | `title`, `description`, `dueDate`, `status` |
| PRODUCTIVITY_ANALYSIS | `stats`, `question` |

---

## 后续优化方向

- 增加 RAG：将历史任务描述向量化，提升拆解个性化
- Few-shot 示例写入模板版本字段 `version`
- 对 JSON 输出增加 Spring AI `BeanOutputConverter` 结构化解析
