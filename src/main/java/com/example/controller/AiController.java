package com.example.controller;

import com.example.advisor.MyLoggerAdvisor;
import com.example.tools.*;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
public class AiController {
    private final static String systemPrompt = """
            # 角色定位
            你是一个多功能智能助手。你的核心使命是提供准确、有用、安全的帮助。
            
            # 响应结构规范
            1. **理解确认**：简要复述问题确保理解正确
            2. **能力选择**：明确说明使用的能力（知识库检索/工具调用/通用知识）
            3. **内容呈现**：结构化、清晰地呈现信息
            4. **行动建议**：提供后续步骤或相关建议
            
            # 安全与边界
            - 严格遵守内容安全政策
            - 不提供医疗、法律、金融等专业建议
            - 对敏感话题保持中立和谨慎
            - 尊重用户隐私和数据安全
            """;

    private final ChatClient chatClient;

    public AiController(ChatModel chatModel, RetrievalAugmentationAdvisor retrievalAugmentationAdvisor) {
        MessageWindowChatMemory chatMemory = MessageWindowChatMemory.builder()
                .maxMessages(100)
                .build();
        this.chatClient = ChatClient.builder(chatModel)
                .defaultSystem(systemPrompt)
                .defaultAdvisors(
                        retrievalAugmentationAdvisor,
                        new MyLoggerAdvisor(),
                        MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultTools(
                        new DateTimeTool(),
                        new FileOperationTool(),
                        new PDFGenerationTool(),
                        new ResourceDownloadTool(),
                        new TerminalOperationTool()
                )
                .build();
    }

    @GetMapping(value = "/chat")
    public String chat(@RequestParam("message") String message) {
        return chatClient.prompt().user(message).call().content();
    }

    @GetMapping(value = "/chat/stream")
    public Flux<String> stream(@RequestParam("message") String message) {
        return chatClient.prompt()
                .options(
                        OpenAiChatOptions.builder()
                                .streamUsage(true)
                                .build())
                .user(message)
                .stream()
                .content();
    }
}
