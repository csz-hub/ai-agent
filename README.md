# AI Agent

> 一个智能AI代理系统，提供对话、RAG检索、工具调用等能力

## 项目简介

本项目是一个基于Spring Boot 3.5.0和Java 21开发的智能AI Agent系统，集成了阿里云DashScope提供的AI能力。系统提供了丰富的工具集成、RAG检索增强生成、对话管理等功能。

### 核心特性

- **丰富工具集成**：内置PDF生成、终端操作、文件操作等多种工具
- **RAG检索增强**：基于qdrant的向量存储，支持文档检索增强生成
- **智能对话管理**：支持多轮对话、对话历史管理、上下文保持

## 效果图展示

项目没前端，有点难看(/▽＼)

![image-20251030163909778](README.assets/image-20251030163909778.png)![image-20251030164103904](README.assets/image-20251030164103904.png)![image-20251030164658134](README.assets/image-20251030164658134.png)![image-20251030164739673](README.assets/image-20251030164739673.png)

## 技术栈

- **基础框架**：Spring Boot 3.5.0
- **开发语言**：Java 21
- **数据库**：qdrant (向量存储)
- **AI集成**：Spring AI 1.0.3 + 阿里云DashScope

## 快速开始

配置AI服务密钥，修改数据库配置，完成后就可以启动项目了

```yaml
  ai:
    openai:
#      TODO 修改ai配置，项目使用的是阿里云的dashscope，可以更换为其他openai兼容的ai
      api-key: ${api-key}
      base-url: https://dashscope.aliyuncs.com/compatible-mode
      chat:
        options:
          model: qwen-plus
      embedding:
        options:
          model: text-embedding-v3
#      TODO 修改数据库配置
    vectorstore:
      qdrant:
        host: localhost
        port: 6334
        collection-name: ai_agent
        use-tls: false
        initialize-schema: true
```

通过接口访问项目：

- ai聊天接口：http://localhost:8080/chat?message=
- ai流式聊天接口：http://localhost:8080/chat/stream?message=

