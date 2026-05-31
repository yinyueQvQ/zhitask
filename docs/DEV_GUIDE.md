# 本地开发指南

## 环境要求

- JDK 21+
- Maven 3.9+（或使用项目 `mvnw`）
- Node.js 20+（前端）

## 快速启动

### 1. 后端

```bash
# Windows
.\mvnw.cmd spring-boot:run

# 或指定 profile
set SPRING_PROFILES_ACTIVE=dev
.\mvnw.cmd spring-boot:run
```

默认 **dev** 配置使用内存 H2，**无需安装 PostgreSQL**。

- API: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui.html
- H2 控制台: http://localhost:8080/h2-console（JDBC URL: `jdbc:h2:mem:zhirenwu`）

**演示账号：** `demo` / `demo123`

### 2. 前端

```bash
cd frontend
npm install
npm run dev
```

访问 http://localhost:5173 ，Vite 已代理 `/api` 到后端。

### 3. Docker 全栈

```bash
docker compose up --build
```

- 前端: http://localhost
- 后端: http://localhost:8080

## 配置真实 LLM

### Mock 是什么？

**Mock = 模拟模式**：不调用外部大模型，后端返回**写死在代码里的假回复**，用来：
- 本地开发、答辩演示
- 没有 API Key 也能跑通全流程
- **不花钱**

所以你看到的优先级建议每条都一样，是因为 Mock 里以前只有一句固定模板（现已改成会根据任务标题略作变化，但仍不是真 AI）。

### 接入真实 API（DeepSeek 推荐）

1. 注册 [DeepSeek 开放平台](https://platform.deepseek.com)，创建 API Key  
2. 复制配置：

```powershell
copy .env.example .env
# 编辑 .env，填入 OPENAI_API_KEY=sk-你的密钥，确认 AI_MOCK_ENABLED=false
```

3. 用脚本启动（自动读 `.env`）：

```powershell
.\run-with-ai.ps1
```

或手动设环境变量：

```powershell
$env:AI_MOCK_ENABLED = "false"
$env:OPENAI_API_KEY = "sk-你的密钥"
$env:OPENAI_BASE_URL = "https://api.deepseek.com"
$env:OPENAI_MODEL = "deepseek-chat"
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
.\mvnw.cmd spring-boot:run
```

4. **重启后端**后，再点「优先级建议 / 一键拆解 / AI 教练」，回复会来自真实模型。

> Key 调用失败时会自动降级回 Mock，并在后端日志里打印 `LLM call failed, fallback to mock`。

## 提交作业清单对照

| 提交物 | 位置 |
|--------|------|
| 代码仓库 | 本 Git 仓库 |
| 系统架构图 | `docs/ARCHITECTURE.md` |
| Prompt 报告 | `docs/PROMPT_REPORT.md` |
| ER / 数据库设计 | `docs/DATABASE.md` |
| docker-compose | 根目录 |
| 演示视频 | 需自行录制并链接到 README（README 未修改） |
