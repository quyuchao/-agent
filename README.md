# 🧑‍🏫 劳峰 — AI 升学规划助手

> 模拟张雪峰风格的高考志愿填报 + 考研规划 AI 智能体
>
> Spring AI + DeepSeek + uni-app 全栈 | SSE 流式 | RAG 知识库 | 联网搜索

[![License](https://img.shields.io/badge/license-MIT-blue)](LICENSE)
[![Java](https://img.shields.io/badge/Java-21-orange)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.14-brightgreen)](https://spring.io/projects/spring-boot)
[![Spring AI](https://img.shields.io/badge/Spring%20AI-1.1.2-green)](https://spring.io/projects/spring-ai)
[![Vue](https://img.shields.io/badge/Vue-3-4fc08d)](https://vuejs.org/)

---

## ⚠️ 安全提示

**部署前必须做：**

1. 修改 `application.yml` 中的默认密钥 — 所有敏感配置已改用 `${ENV_VAR:placeholder}` 占位符
2. 配置环境变量（参考 [env.example](env.example)）
3. 修改 `CorsConfig.java` 中的 CORS 允许域名
4. 添加 API 调用认证（当前无鉴权）

```bash
# 复制环境变量模板，填入真实密钥
cp env.example .env
```

---

## ✨ 核心特性

- 🎓 **高考志愿填报** — 30+ 专业红黑榜、6 档分数段策略、文理分科指导
- 📚 **考研规划** — 选专业五步法、选学校五步法、学硕 vs 专硕
- 💼 **就业分析** — 行业趋势（AI/新能源/芯片）、薪资对比、经济账计算
- 🔍 **联网搜索** — 实时查询院校分数线、招生政策、就业率
- 📄 **网页抓取** — 获取招生章程、专业介绍详情（含 SSRF 防护）
- 🧠 **RAG 知识库** — 6 大知识库文档，向量检索增强回答
- 💬 **SSE 流式输出** — 实时打字机效果 + 工具调用可视化
- 💾 **对话记忆** — 文件持久化（Kryo 序列化），服务重启不丢失
- 🎨 **张雪峰式人设** — 口语化风格、反问句式、三级怼人话术

---

## 🚀 快速开始

### 环境要求

| 工具 | 版本 |
|------|------|
| JDK | 21+ |
| Maven | 3.9+ |
| Node.js | 20+ |
| PostgreSQL | 16+ (需要 pgvector 扩展) |

### 1. 配置环境变量

```bash
cp env.example .env
# 编辑 .env，填入你的 DeepSeek API Key 等配置
```

### 2. 启动后端

```bash
# Windows
.\start-backend.bat

# Linux / macOS
./mvnw spring-boot:run -DskipTests
```

后端启动在 `http://localhost:8123/api`

### 3. 启动前端

```bash
cd q-ai-agent-frontend/gaokao-ai-assistant
npm install
npm run dev:h5
```

前端启动在 `http://localhost:3000`

### 4. （可选）启动 MCP 图片搜索服务

```bash
cd qyc-image-search-mcp-server
../mvnw spring-boot:run -DskipTests
```

---

## 🏗️ 架构概览

```
用户 (uni-app H5)
  │  SSE / POST
  ▼
AiController           ← REST API 层
  │
  ▼
GKApp                  ← 核心编排层
  ├─ ChatClient        ← DeepSeek API (OpenAI 兼容)
  ├─ Advisors          ← 日志 / Re2推理 / 对话记忆 / RAG检索
  ├─ ToolCallbacks     ← 联网搜索 / 网页抓取 / 文件操作
  └─ Sinks.Many        ← 工具调用事件 → SSE 推前端
  │
  ├─ VectorStore       ← RAG 知识库检索
  ├─ FileBasedChatMemory ← Kryo 文件持久化记忆
  └─ PostgreSQL        ← PgVector 向量存储
```

**数据流**（SSE 流式 + 工具调用）：

```
[STATUS] 分析中...
[STATUS] 搜索最新招生信息...
[THINKING_END]
[TOOL_CALL] WebSearchTool | {"query":"2025清华大学录取分数线"}
[TOOL_RESULT] 【1】清华大学2025年...
[TOOL_CALL] WebScrapingTool | ...
[TOOL_RESULT] 网页标题：招生章程...
你好同学，根据搜索结果...（AI 回答流式输出）
```

---

## 📖 API 端点

| 方法 | 路径 | 说明 |
|------|------|------|
| GET/POST | `/api/ai/gk_app/chat` | 基础对话 (SSE流式) |
| GET/POST | `/api/ai/gk_app/chat_with_tools` | 对话 + 工具调用 (SSE流式) |
| GET | `/api/swagger-ui.html` | API 文档 (Knife4j) |
| GET | `/api/actuator/health` | 健康检查 |

---

## 🛠️ 工具列表

| 工具 | 功能 | 安全措施 |
|------|------|---------|
| `WebSearchTool` | 百度搜索前 5 条结果 | 10s 超时 |
| `WebScrapingTool` | 网页文本抓取 (≤3000字) | SSRF 防护 / 8s超时 / 1MB限制 |
| `FileOperationTool` | 文件读写 | 路径遍历防护 |
| `TerminateTool` | 终止对话 | — |

---

## 📁 项目结构

```
q-ai-agent/
├── src/main/java/com/qyc/qaiagent/
│   ├── app/GKApp.java              # 核心应用编排
│   ├── controller/AiController.java # REST API
│   ├── config/SystemPrompt.java    # 劳峰人设 (198行6章)
│   ├── tools/                      # 工具层 (搜索/抓取/文件/终止)
│   ├── rag/                        # RAG 检索增强
│   ├── advisor/                    # ChatClient Advisor
│   └── chatmemory/                 # 对话记忆持久化
├── q-ai-agent-frontend/            # uni-app 前端
├── qyc-image-search-mcp-server/    # MCP 图片搜索子服务
├── docs/                           # 项目文档
├── env.example                     # 环境变量模板
└── LICENSE
```

详见 [完整项目文档](read.md)

---

## 🙋 劳峰人设

劳峰是一个**口语化、接地气**的高考志愿规划专家，核心原则：

- **就业第一** — "读大学是为了就业，不是为了面子"
- **性价比优先** — "双非计算机 > 985生化环材"
- **诚实透明** — "不确定的数据必须明说，绝不编造"
- **不贩卖焦虑** — "说实话但不制造恐慌，给方案不给绝望"

人设详情见 [docs/劳峰.skill.md](docs/劳峰.skill.md) 和 [SystemPrompt.java](src/main/java/com/qyc/qaiagent/config/SystemPrompt.java)

---

## 📄 许可证

MIT License • 详见 [LICENSE](LICENSE)
