# HuoShanAiInvoke 使用说明

## 概述

`HuoShanAiInvoke` 是一个用于调用火山引擎（VolcEngine）豆包（Doubao）AI 模型的 Java 工具类。通过该类可以方便地与火山引擎方舟平台进行交互，实现文本对话和多模态输入功能。

***

## 依赖配置

### Maven 依赖

在 `pom.xml` 中已配置以下依赖：

```XML
<!-- 兼容+火山 -->
<dependency>
    <groupId>javax.annotation</groupId>
    <artifactId>javax.annotation-api</artifactId>
    <version>1.3.2</version>
</dependency>

<dependency>
    <groupId>com.volcengine</groupId>
    <artifactId>volcengine-java-sdk-ark-runtime</artifactId>
    <version>2.0.0</version>
    <exclusions>
        <exclusion>
            <groupId>commons-lang</groupId>
            <artifactId>commons-lang</artifactId>
        </exclusion>
    </exclusions>
</dependency>

<!-- commons-lang -->
<dependency>
    <groupId>com.volcengine</groupId>
    <artifactId>volcengine-java-sdk-ark</artifactId>
    <version>1.0.20</version>
</dependency>
```

***

## 环境变量配置

### Windows Command Prompt (cmd)

```cmd
set ARK_API_KEY= “your api-key“
```

### Windows PowerShell

```powershell
$env:ARK_API_KEY = “your api-key“
```

### Linux / macOS

```bash
export ARK_API_KEY=“your api-key“
```

### 验证配置

```cmd
echo %ARK_API_KEY%
```

预期输出：`“`

```cmd
“your api-key“
```

&#x20;` ”`

***

## 使用方法

### 1. 基础文本对话

```java
package com.qyc.qaiagent.demo.invoke;

import com.volcengine.ark.runtime.model.completion.chat.ChatCompletionRequest;
import com.volcengine.ark.runtime.model.completion.chat.ChatMessage;
import com.volcengine.ark.runtime.model.completion.chat.ChatMessageRole;
import com.volcengine.ark.runtime.service.ArkService;
import okhttp3.ConnectionPool;
import okhttp3.Dispatcher;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class HuoShanAiInvoke {
    
    // 从环境变量读取 API Key
    static String apiKey = System.getenv("ARK_API_KEY");
    
    // 默认服务地址（北京区域）
    static String baseUrl = "https://ark.cn-beijing.volces.com/api/v3";
    
    // 连接池配置
    static ConnectionPool connectionPool = new ConnectionPool(5, 1, TimeUnit.SECONDS);
    static Dispatcher dispatcher = new Dispatcher();
    
    // 初始化 Ark 服务
    static ArkService service = ArkService.builder()
            .dispatcher(dispatcher)
            .connectionPool(connectionPool)
            .baseUrl(baseUrl)
            .apiKey(apiKey)
            .build();

    public static void main(String[] args) {
        System.out.println("----- 文本对话测试 -----");
        
        // 构建消息列表
        final List<ChatMessage> messages = new ArrayList<>();
        final ChatMessage userMessage = ChatMessage.builder()
                .role(ChatMessageRole.USER)
                .content("你好，豆包！")
                .build();
        messages.add(userMessage);

        // 构建请求
        ChatCompletionRequest chatCompletionRequest = ChatCompletionRequest.builder()
                .model("doubao-seed-2-0-pro-260215")  // 指定模型 ID
                .messages(messages)
                .build();

        // 发送请求并输出结果
        service.createChatCompletion(chatCompletionRequest)
                .getChoices()
                .forEach(choice -> System.out.println(choice.getMessage().getContent()));

        // 关闭服务
        service.shutdownExecutor();
    }
}
```

### 2. 多模态输入（图片+文本）

```java
public class HuoShanAiInvoke {
    // ... 初始化代码同上 ...

    public static void main(String[] args) {
        System.out.println("----- 图片输入测试 -----");
        
        final List<ChatMessage> messages = new ArrayList<>();
        final List<ChatCompletionContentPart> multiParts = new ArrayList<>();
        
        // 添加图片内容
        multiParts.add(ChatCompletionContentPart.builder()
                .type("image_url")
                .imageUrl(new ChatCompletionContentPart.ChatCompletionContentPartImageURL(
                        "https://example.com/image.jpg"
                ))
                .build());
        
        // 添加文本内容
        multiParts.add(ChatCompletionContentPart.builder()
                .type("text")
                .text("这是什么图片？")
                .build());

        final ChatMessage userMessage = ChatMessage.builder()
                .role(ChatMessageRole.USER)
                .multiContent(multiParts)
                .build();
        messages.add(userMessage);

        ChatCompletionRequest chatCompletionRequest = ChatCompletionRequest.builder()
                .model("doubao-seed-2-0-pro-260215")
                .messages(messages)
                .build();

        service.createChatCompletion(chatCompletionRequest)
                .getChoices()
                .forEach(choice -> System.out.println(choice.getMessage().getContent()));

        service.shutdownExecutor();
    }
}
```

***

## 运行方式

### 方式一：Maven 编译运行

```cmd
cd D:\qyc-yp-ai\Test-ai-01\q-ai-agent
set ARK_API_KEY=“your api-key“
mvn compile
mvn exec:java -Dexec.mainClass="com.qyc.qaiagent.demo.invoke.HuoShanAiInvoke"
```

### 方式二：打包后运行

```cmd
cd D:\qyc-yp-ai\Test-ai-01\q-ai-agent
set ARK_API_KEY=“your api-key“
mvn clean package -DskipTests
java -jar target/q-ai-agent-0.0.1-SNAPSHOT.jar
```

***

## 配置参数说明

| 参数               | 说明           | 默认值                                        |
| ---------------- | ------------ | ------------------------------------------ |
| `ARK_API_KEY`    | 火山引擎 API Key | 从环境变量读取                                    |
| `baseUrl`        | API 服务地址     | `https://ark.cn-beijing.volces.com/api/v3` |
| `model`          | 模型 ID        | `doubao-seed-2-0-pro-260215`               |
| `connectionPool` | 连接池大小        | 5 个连接                                      |

***

## 常见问题

### 问题 1：环境变量未设置

**现象**：

```
Exception in thread "main" java.lang.IllegalArgumentException: apiKey cannot be null
```

**解决方案**：

```cmd
set ARK_API_KEY= “your api-key”
```

### 问题 2：依赖缺失

**现象**：

```
java.lang.NoClassDefFoundError: okhttp3/ConnectionPool
```

**解决方案**：

```cmd
mvn clean install -DskipTests
```

### 问题 3：API Key 无效

**现象**：

```
com.volcengine.ark.runtime.exception.AuthenticationException: Unauthorized
```

**解决方案**：

- 检查 API Key 是否正确
- 确保 API Key 未过期
- 确认账户有足够的额度

***

## 可用模型列表

| 模型名称            | 模型 ID 示例                     | 说明      |
| --------------- | ---------------------------- | ------- |
| 豆包 Seed 2.0 Pro | `doubao-seed-2-0-pro-xxxxxx` | 支持多模态输入 |
| 豆包 4.0          | `doubao-4-0-xxxxxx`          | 基础文本模型  |

> **注意**：模型 ID 需要在火山引擎控制台创建推理接入点后获取。

***

## 参考链接

- [火山引擎方舟平台](https://www.volcengine.com/product/ark)
- [火山引擎 API 文档](https://www.volcengine.com/docs/82379/1069475)
- [SDK GitHub 仓库](https://github.com/volcengine/volcengine-java-sdk)

