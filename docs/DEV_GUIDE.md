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

复制 `.env.example` 为环境变量或写入 `application.yml`：

```yaml
app.ai.mock-enabled: false
spring.ai.openai.api-key: sk-你的密钥
spring.ai.openai.base-url: https://api.deepseek.com  # 或其他兼容端点
```

## 提交作业清单对照

| 提交物 | 位置 |
|--------|------|
| 代码仓库 | 本 Git 仓库 |
| 系统架构图 | `docs/ARCHITECTURE.md` |
| Prompt 报告 | `docs/PROMPT_REPORT.md` |
| ER / 数据库设计 | `docs/DATABASE.md` |
| docker-compose | 根目录 |
| 演示视频 | 需自行录制并链接到 README（README 未修改） |
