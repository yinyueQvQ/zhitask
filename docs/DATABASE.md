# 数据库设计（ER 说明）

## ER 关系图

```mermaid
erDiagram
    USERS ||--o{ TASKS : owns
    USERS ||--o{ CATEGORIES : owns
    USERS ||--o{ CHAT_SESSIONS : owns
    CATEGORIES ||--o{ TASKS : categorizes
    TASKS ||--o{ TASKS : parent_child
    CHAT_SESSIONS ||--o{ CHAT_MESSAGES : contains
    PROMPT_TEMPLATES ||--|| PROMPT_TYPE : defines

    USERS {
        bigint id PK
        varchar username UK
        varchar email UK
        varchar password_hash
    }

    TASKS {
        bigint id PK
        bigint user_id FK
        bigint parent_id FK
        bigint category_id FK
        varchar title
        text description
        varchar status
        varchar priority
        date due_date
        boolean ai_suggested
        boolean deleted
    }

    CATEGORIES {
        bigint id PK
        bigint user_id FK
        varchar name
        varchar color
    }

    PROMPT_TEMPLATES {
        bigint id PK
        varchar prompt_type UK
        text system_prompt
        text user_prompt_template
        int version
    }

    CHAT_SESSIONS {
        bigint id PK
        bigint user_id FK
        varchar title
    }

    CHAT_MESSAGES {
        bigint id PK
        bigint session_id FK
        varchar role
        text content
    }
```

## 索引设计

| 表 | 索引 | 用途 |
|----|------|------|
| users | username, email | 登录查询 |
| tasks | user_id, status, parent_id, due_date | 列表筛选、统计 |
| categories | user_id | 用户分类列表 |
| chat_messages | session_id | 按会话加载历史 |
| prompt_templates | prompt_type (unique) | 按类型取激活模板 |

## 逻辑删除

`tasks.deleted = true` 表示软删除，避免误删丢失历史。
