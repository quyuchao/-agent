# 劳峰·升学规划 AI 助手 (q-ai-agent)

> 模拟张雪峰风格的高考志愿 + 考研规划 AI 智能体，Spring AI + DeepSeek + uni-app 全栈项目

---

## 环境要求

| 工具 | 版本 | 路径 |
|------|------|------|
| JDK | **21** | `D:\java ruanjian\jdk-21.0.2` |
| Maven | 3.9+ (wrapper) | `./mvnw.cmd` |
| Node.js | 20 | 系统 PATH |
| Sass | ^1.77+ | 前端依赖（需支持 `silenceDeprecations`） |

> ⚠️ **系统 `JAVA_HOME` 当前指向 JDK 8**，启动脚本已强制覆盖为 Java 21，手动编译需先 `export JAVA_HOME="D:\java ruanjian\jdk-21.0.2"`

---

## 快速启动

### 一键启动
```powershell
# PowerShell
.\start.ps1

# 或双击
start.bat
```

### 分别启动
```bash
# 终端1: 后端 (端口 8123)
./mvnw spring-boot:run -DskipTests

# 终端2: 前端 (端口 3000)
cd q-ai-agent-frontend/gaokao-ai-assistant
npm run dev:h5
```

浏览器打开 `http://localhost:3000`

---

## 项目结构

```
q-ai-agent/
├── start.bat / start.ps1               # 一键启动脚本
├── start-backend.bat                   # 后端独立启动
├── pom.xml                             # Maven 配置 (Spring Boot 3.5.14, Spring AI 1.1.2)
├── archived/                           # 已归档代码（未注册工具，保留供参考）
├── docs/                               # 项目文档
│   ├── 劳峰.skill.md                   # ★ 完整人设文档（540行，高考+考研+就业）
│   ├── code规范.md                      # 代码规范
│   ├── 高考志愿ai方案.md                # AI 方案文档
│   └── HuoShanAiInvoke使用说明.md       # 火山 AI SDK 说明
├── src/main/java/com/qyc/qaiagent/
│   ├── QAiAgentApplication.java        # Spring Boot 入口
│   ├── app/
│   │   └── GKApp.java                  # ★ 核心应用（对话/流式/工具/工具事件）
│   ├── agent/
│   │   ├── BaseAgent.java              # Agent 基类 @Deprecated
│   │   ├── ReActAgent.java             # ReAct 模式 @Deprecated
│   │   ├── ToolCallAgent.java          # 工具调用 Agent @Deprecated
│   │   └── QuManus.java                # 超级智能体 @Deprecated（仅兼容 /manus/chat）
│   ├── controller/
│   │   └── AiController.java           # REST API（SSE 流式 + 普通）
│   ├── config/
│   │   ├── SystemPrompt.java           # ★ 劳峰人设 System Prompt（198行，6章）
│   │   └── CorsConfig.java             # 跨域配置
│   ├── advisor/
│   │   ├── MyLoggerAdvisor.java        # 请求日志（流式不透传聚合器）
│   │   └── ReReadingAdvisor.java       # Re2 推理增强（可选）
│   ├── tools/
│   │   ├── ToolRegistration.java       # 工具注册
│   │   ├── ObservableToolCallback.java # ★ 工具包装器（拦截调用→发射 SSE 事件+调用上限保护）
│   │   ├── WebSearchTool.java          # 百度搜索（SearchAPI.io，10s超时）
│   │   ├── WebScrapingTool.java        # 网页抓取（Jsoup，含 SSRF 防护）
│   │   ├── FileOperationTool.java      # 文件读写（路径遍历防护）
│   │   └── TerminateTool.java          # 终止对话
│   ├── rag/
│   │   ├── GKAppVectorStoreConfig.java # 向量存储（SimpleVectorStore，异步加载文档）
│   │   ├── GKAppDocumentLoader.java    # Markdown 文档加载
│   │   ├── QueryRewriter.java          # 查询重写
│   │   └── MyKeywordEnricher.java      # 关键词增强
│   ├── chatmemory/
│   │   └── FileBasedChatMemory.java    # 文件持久化对话记忆（Kryo 序列化）
│   └── constant/
│       └── FileConstant.java           # 文件路径常量
├── src/test/java/com/qyc/qaiagent/
│   └── demo/                           # AI SDK 调用示例（已移出生产代码）
├── src/main/resources/
│   └── application.yml                 # 应用配置（DeepSeek API、PgVector、端口）
└── q-ai-agent-frontend/gaokao-ai-assistant/
    ├── index.html                      # ★ Remix Icon CDN 引入
    ├── vite.config.ts                  # Vite 配置（SCSS 全局变量、API 代理）
    ├── .env / .env.production          # 环境变量（API base URL）
    └── src/
        ├── pages/ai/index.vue          # ★ 核心：劳峰聊天页面（SSE+打字机+工具可视化+分类标签）
        ├── pages/agent/index.vue       # Manus 智能体页面（待废弃）
        ├── stores/aiSession.ts         # ★ Pinia 会话持久化（localStorage 多会话管理）
        ├── types/index.ts              # TypeScript 类型定义
        ├── utils/request.ts            # HTTP 请求 + SSE 解析器
        ├── utils/format.ts             # 格式化工具
        ├── services/api.ts             # API 接口定义
        ├── styles/variables.scss       # SCSS 全局变量（蓝+暖橙双色系统）
        └── styles/common.scss          # 全局样式
```

---

## 劳峰·技能矩阵

| 领域 | 覆盖内容 |
|------|---------|
| **高考志愿** | 院校选择、30+专业红黑榜、6档分数段策略、文理分科、经济账计算 |
| **文科考公** | "法学财会汉语言"七字真言、考公路径、证书策略 |
| **考研规划** | 选专业五步法、选学校五步法、学硕vs专硕、跨考规则、复习全程规划 |
| **就业分析** | 行业趋势（AI冲击/CS内卷/新能源/医疗器械）、薪资对比 |
| **家庭决策** | 5档家庭背景分层（农村贫困→有行业资源）、针对性话术 |

---

## 劳峰人设

| 维度 | 说明 |
|------|------|
| **人格来源** | `docs/劳峰.skill.md`（540行完整定义） |
| **运行时 Prompt** | `SystemPrompt.java`（198行，6章，精选核心内容） |
| **说话风格** | 口语化、反问句式、对比表达、三级怼人话术（温和/直接/爆炸） |
| **视觉主题** | 暖橙色 #FF6B35 + 科技蓝 #1677FF 双色系统 |
| **图标方案** | Remix Icon（MIT 开源，2500+ 图标，CDN 引入） |

---

## API 端点

| 方法 | 路径 | 说明 | 工具可视化 |
|------|------|------|-----------|
| GET/POST | `/api/ai/gk_app/chat` | 基础对话 | ❌ |
| GET/POST | `/api/ai/gk_app/chat_with_tools` | 对话 + 联网搜索 + 工具可视化 | ✅ |
| GET/POST | `/api/ai/manus/chat` | Manus 超级智能体（待废弃） | ❌ |
| GET | `/api/swagger-ui.html` | API 文档 | - |
| GET | `/api/actuator/health` | 健康检查 | - |

---

## 架构数据流

```
用户输入（前端 uni-app H5）
  │
  ├─ 通过 Vite 代理 (/api → localhost:8123)
  │
  ▼
AiController (Spring Boot)
  │
  ▼
GKApp.doChatWithToolsByStream()
  │
  ├─ Flux.concat(
  │    ├─ [STATUS] 状态事件（→ 前端 thinking 阶段）
  │    │    ├─ "收到，让我看看你的问题..."
  │    │    ├─ "正在分析你的情况..."
  │    │    └─ "正在搜索最新招生和就业信息..."
  │    │
  │    ├─ [THINKING_END] 分隔标记（→ 前端切换到 typing 阶段）
  │    │
  │    └─ Flux.merge(
  │         ├─ toolEventsFlux（来自 Sinks.Many）
  │         │    ├─ [TOOL_CALL] 工具调用事件（ObservableToolCallback 拦截）
  │         │    │    └─ 名称 + 参数 JSON → 前端暂存 pendingToolCalls
  │         │    └─ [TOOL_RESULT] 工具结果事件
  │         │         └─ 结果摘要（最大500字）→ 前端回填最后一条
  │         │
  │         └─ aiResponseFlux ← ChatClient.stream().content()
  │              ├─ SystemPrompt（劳峰人设，198行6章）
  │              ├─ MessageChatMemoryAdvisor（多轮对话记忆）
  │              ├─ ToolCallbacks → ObservableToolCallback 包装
  │              │    ├─ WebSearchTool / WebScrapingTool / FileOperationTool
  │              │    └─ TerminateTool（前端自动过滤，不展示）
  │              ├─ DeepSeek API (deepseek-chat)
  │              └─ .doFinally() → toolEventSink.tryEmitComplete() ★ 保证 merge 正常终止
  │       )
  │  )
```

---

## 前端功能

| 功能 | 实现 |
|------|------|
| **SSE 流式接收** | Fetch API + ReadableStream 手动解析，POST JSON body 避免 URL 暴露 |
| **打字机效果** | requestAnimationFrame 逐字输出（~240字/秒），done 后自然收敛到 idle |
| **停止生成** | 发送按钮在生成中变为红色停止按钮，click → `SseEmitter.abort()` → 缓冲区刷新 |
| **消息复制** | 每条 AI 消息下方"复制"按钮 → `uni.setClipboardData` → ✓已复制 |
| **重新生成** | AI 消息下方"重新生成"按钮 → 删除旧回答 → 原问题重发 |
| **多行输入** | `<textarea auto-height>`，Enter 发送 / Shift+Enter 换行，最大 2000 字符 |
| **智能滚动** | 监听 `@scroll` 检测用户手动上滑 → 新消息不强制滚底 → 显示 ↓ FAB |
| **消息分组** | 同角色 2 分钟内连续消息视觉合并（仅首条显示头像，间距紧凑） |
| **时间分隔线** | 间隔 > 3 分钟显示"刚刚"/"5分钟前"/"今天 14:30"/"昨天" |
| **头像渐变** | 用户(蓝) / AI(橙) / 工具(紫) 三色渐变头像 |
| **气泡视觉** | iMessage 风格：渐变背景 + 微阴影 + 分组圆角衔接 |
| **代码块** | Catppuccin 暗色主题 + Cascadia Code 字体 |
| **Markdown 表格** | 斑马纹 + 蓝色表头 + 圆角 |
| **工具调用可视化** | 内联到 AI 气泡内（"调用了 N 个工具"，默认折叠，点击展开详情）；TerminateTool 自动过滤 |
| **三阶段状态机** | idle → thinking（头像脉冲+气泡动画）→ typing（打字光标）→ idle |
| **网络断连提示** | `uni.onNetworkStatusChange` 监听，顶部红色提示条 |
| **推荐问题 Chips** | 输入框上方横滑推荐，根据对话上下文动态切换 |
| **会话管理** | 重命名/置顶/删除/搜索/清空全部，长按弹出操作菜单 |
| **分类标签** | 🎓 高考志愿 / 📚 考研规划 快捷切换（自动根据首条消息标记） |
| **编辑重发** | 长按用户消息 → 复制到输入框 → 修改后发送 |
| **会话持久化** | Pinia store + localStorage（刷新不丢、多会话切换、草稿保存） |
| **时间段问候** | 根据当前时间动态切换欢迎语（早上/上午/下午/晚上/深夜） |
| **图标方案** | Remix Icon（MIT 开源 CDN，替换所有 Emoji） |
| **Markdown 渲染** | marked 库（Github Flavored Markdown） |
| **响应式修复** | Proxy 响应式 + streamingDone 标志防过早终止 |

---

## 工具列表

| 工具 | 功能 | 安全措施 |
|------|------|---------|
| `WebSearchTool` | 百度搜索（SearchAPI.io），返回标题+摘要+链接（前5条） | 10s 超时 |
| `WebScrapingTool` | 网页抓取（Jsoup），返回文本摘要（最大3000字） | SSRF 防护（禁内网IP/localhost/非http协议）、8s超时、1MB限制 |
| `TerminateTool` | 终止对话 | - |
| `FileOperationTool` | 文件读写 | 路径遍历防护 |
| `ObservableToolCallback` | **工具包装器**：拦截调用→发射SSE事件→计数上限保护 | 单次请求上限5次工具调用 |

---

## 关键设计决策

### 1. 为什么没有用 `@use` 替代 Sass `@import`
uni-app 将所有组件样式拼接为一个样式表。`@use` 必须在文件顶部，拼接后第二个组件的 `@use` 会在中间位置，违反 Sass 规则。**只能使用 `@import`**，并通过 `silenceDeprecations` 消除废弃警告（需 Sass ≥ 1.71）。

### 2. 为什么 RAG (QuestionAnswerAdvisor) 不在流式端点中
DeepSeek 不提供 Embedding API。`QuestionAnswerAdvisor` 需要调用 Embedding 模型来向量化查询 → 调用 DeepSeek 的 `/v1/embeddings` → 接口不存在 → **整条 SSE 流被阻塞**。RAG 检索走独立的非流式端点 `/gk_app/chat_with_rag`。

### 3. 为什么 MyLoggerAdvisor 去掉了 ChatClientMessageAggregator
`ChatClientMessageAggregator` 会缓冲整个 SSE 流，等所有数据到达后才放行 → 等效于把流式降级成非流式。改为 `doOnNext` + `doOnComplete` 直接透传。

### 4. 文件持久化对话记忆
`FileBasedChatMemory` 使用 Kryo 序列化到 `tmp/chat-memory/`，服务重启不丢失。前端会话通过 Pinia store + localStorage 持久化，chatId 与后端一一对应。

### 5. 工具调用可视化

**后端**：`ObservableToolCallback` 包装每个 `ToolCallback`，在 `call()` 前后通过 `Sinks.Many` 发射 `[TOOL_CALL]`/`[TOOL_RESULT]` 事件。通过 `Flux.merge(toolEvents, aiContent)` 保证事件和内容按时间顺序交错到达。AI 流结束时通过 `.doFinally()` 调用 `toolEventSink.tryEmitComplete()` 关闭工具事件流，解决 `Flux.merge` 因工具流永不完成而永不终止的问题。

**前端**：工具调用不再作为独立消息气泡，改为内联到 AI 消息气泡内部（`toolCalls` 数组）。流式过程中 `[TOOL_CALL]`/`[TOOL_RESULT]` 暂存到本地 `pendingToolCalls` 数组，流结束后挂载到 AI 消息上。UI 渲染为"🔍 调用了 N 个工具"折叠摘要行（默认折叠），点击展开查看每个工具的名称/参数/结果详情。`TerminateTool`（内部收工信号）在 `[TOOL_CALL]` 阶段直接过滤，不展示给用户。旧格式的独立工具消息气泡保留兼容。

### 6. 工具安全三层防护
- **第1层**：`ObservableToolCallback` 单次请求上限 5 次工具调用
- **第2层**：`WebScrapingTool` URL 校验（禁内网 IP/域名、非 http 协议，DNS 解析后二次校验 IP）
- **第3层**：`WebSearchTool` 显式 10s 超时

### 7. 前端响应式修复
`aiMessage` 原始对象赋值绕过 Vue Proxy → 改用 `messages.value[idx].content` 通过 Proxy 触发渲染。`streamingDone` 标志防止状态机在 `[THINKING_END]` 后、AI 内容到达前过早终止。

### 8. SSE 用户中止机制
`SseEmitter` 新增 `abort()` 方法和 `isAborted` 标志，区分用户主动停止 vs 异常断开。`fetchSSE` 在捕获 `AbortError` 时静默清理不触发 error。前端发送按钮在生成中变为红色停止按钮，调用 `abort()` → 立即刷新缓冲区 → 保留已输出内容。

### 9. 聊天消息视觉优化
消息气泡采用 iMessage 风格渐变+圆角衔接；同角色 2 分钟内连续消息自动分组（仅首条显示头像）；间隔 > 3 分钟显示时间分隔线；头像按角色三色渐变（用户蓝/AI橙/工具紫）；新消息 0.35s 滑入动画；代码块 Catppuccin 暗色主题；Markdown 表格斑马纹+蓝色表头。用户气泡内 Markdown 自动适配深色背景。

---

## AI 模型配置

```yaml
# application.yml
spring.ai.openai:
  api-key: sk-xxx                    # DeepSeek API Key
  base-url: https://api.deepseek.com
  chat.options.model: deepseek-chat  # 对话模型
```

> **注意**：DeepSeek 只有 Chat API，没有 Embedding API。向量检索需要单独配置 Embedding 服务。

---

## 已知问题与修复记录

| 日期 | 问题 | 修复 |
|------|------|------|
| 2026-06-27 | Sass `@import` 废弃警告 | 升级 sass→1.101.0，添加 `silenceDeprecations` |
| 2026-06-27 | `@use` 在 uni-app 中报错 | 回退 `@import`（uni-app 样式拼接导致 `@use` 不在顶部） |
| 2026-06-27 | SSE 流无数据（`[THINKING_END]` 后卡住） | 去掉 `QuestionAnswerAdvisor`（DeepSeek 无 Embedding API） |
| 2026-06-27 | 流式输出被缓冲 | `MyLoggerAdvisor` 去掉 `ChatClientMessageAggregator` |
| 2026-06-27 | `TerminateTool` 等未注册 | `ToolRegistration` 补全工具列表 |
| 2026-06-27 | Maven 用 JDK 8 编译失败 | `start.ps1` / `start-backend.bat` 强制设 `JAVA_HOME=JDK21` |
| 2026-06-27 | 前端 `renderMessage` 误删 `data:` 字符串 | 删除冗余清洗逻辑 |
| 2026-06-27 | 对话记忆重启丢失 | `InMemoryChatMemoryRepository` → `FileBasedChatMemory` |
| 2026-06-27 | System Prompt 缺少防编造约束 | 追加「诚实原则」+「多轮交互指引」 |
| 2026-06-27 | AI 回答不显示（响应式绕过） | `aiMessage` 原始对象→`messages.value[idx]` 走 Proxy |
| 2026-06-27 | 状态机过早终止 | 新增 `streamingDone` 标志 |
| 2026-06-27 | 前端刷新消息丢失 | Pinia store + localStorage 会话持久化 |
| 2026-06-27 | 无工具调用可视化 | `ObservableToolCallback` + 前端工具气泡 |
| 2026-06-27 | WebScrapingTool 无安全校验 | 新增 `validateUrl()` SSRF 防护 |
| 2026-06-27 | WebSearchTool 无超时 | 显式 10s 超时 |
| 2026-06-27 | 工具调用无上限 | `ObservableToolCallback` 加 `AtomicInteger` 计数（上限5次） |
| 2026-06-27 | SystemPrompt 只覆盖高考 | 升级至198行6章，新增考研+考公+行业趋势 |
| 2026-06-27 | 考研标签点击空白 | 修复 `v-if` 条件遗漏 `kaoyan` |
| 2026-06-27 | 前端 Emoji 风格不统一 | Remix Icon CDN 替换全部 Emoji |
| 2026-06-27 | DeepSeek API Key | 更新至新 Key |
| 2026-06-27 | 无停止生成按钮 | 发送按钮在生成中变为红色停止按钮，`SseEmitter.abort()` 中止 SSE |
| 2026-06-27 | 无消息复制功能 | 每条 AI 消息下方"复制"按钮 + `uni.setClipboardData` |
| 2026-06-27 | 无法重新生成回答 | AI 消息下方"重新生成"按钮，删除旧回答后原问题重发 |
| 2026-06-27 | 输入框仅单行 | `<input>` → `<textarea auto-height>`，支持 Enter/Shift+Enter |
| 2026-06-27 | 无滚动到底部按钮 | 监听 `@scroll` 检测手动上滑 → 显示 ↓ FAB + 新消息计数 |
| 2026-06-27 | 消息气泡视觉效果差 | iMessage 风格渐变+阴影+分组圆角+头像渐变+滑入动画 |
| 2026-06-27 | 无时间分隔 | 间隔 > 3 分钟显示"刚刚"/"X分钟前"/"今天 HH:MM"/"昨天" |
| 2026-06-27 | 消息无分组 | 同角色 2 分钟内连续消息视觉合并（头像仅首条显示） |
| 2026-06-27 | 工具气泡不可折叠 | 点击工具消息头部切换展开/折叠 |
| 2026-06-27 | 无网络断连提示 | `uni.onNetworkStatusChange` 顶部红色提示条 |
| 2026-06-27 | 会话功能弱 | 新增重命名/置顶/删除/搜索/清空，长按菜单+草稿保存 |
| 2026-06-27 | 欢迎页无动态问候 | 根据时间段动态切换欢迎语（6个时段） |
| 2026-06-27 | AI 回复完成后状态不消失 | `done` 处理器改用 `streamingDone` 自然收敛 + 800ms 兜底 |
| 2026-06-27 | 代码块/表格渲染差 | Catppuccin 暗色主题 + Cascadia Code + 斑马纹表格 + Blockquote |
| 2026-06-27 | 推荐问题首次后消失 | 输入框上方横滑 Chips，根据对话上下文动态刷新 |
| 2026-06-28 | **Flux.merge 永不终止（根因）** | `aiResponseFlux.doFinally()` 调用 `toolEventSink.tryEmitComplete()`，保证 merge 两个源都完成 → SSE 正常关闭 |
| 2026-06-28 | **"劳峰正在回复"状态卡死不恢复** | 前端新增 20 秒静默超时守卫：连续无数据自动强制切 idle，覆盖 error/aborted/done/catch 五个出口 |
| 2026-06-28 | **TerminateTool 显示无意义工具消息** | 前端 `[TOOL_CALL]` 处理中判断 `toolName === 'Terminate'` 直接 return，不展示 |
| 2026-06-28 | **工具调用占独立消息气泡（视觉割裂）** | 工具调用改为内联到 AI 气泡内部：`pendingToolCalls` 本地暂存 → 流结束挂载到 `message.toolCalls` → 默认折叠摘要行；旧格式独立 tool 消息兼容保留 |
| 2026-06-28 | **工具卡片始终展开占屏** | `toolCollapsed` 改为 `true`（默认折叠），用户点击再展开 |
