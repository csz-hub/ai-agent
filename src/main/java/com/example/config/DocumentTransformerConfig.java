package com.example.config;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.DocumentTransformer;
import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.model.transformer.KeywordMetadataEnricher;
import org.springframework.ai.model.transformer.SummaryMetadataEnricher;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.List;

@Configuration
public class DocumentTransformerConfig {

    @Bean
    public TextSplitter textSplitter() {
        return TokenTextSplitter.builder()
                .withChunkSize(1000)
                .withMinChunkSizeChars(100)
                .withMinChunkLengthToEmbed(3)
                .build();
    }

    @Bean
    public SummaryMetadataEnricher summaryMetadataEnricher(ChatModel chatModel) {
        return new SummaryMetadataEnricher(chatModel,
                List.of(
                        SummaryMetadataEnricher.SummaryType.PREVIOUS,
                        SummaryMetadataEnricher.SummaryType.CURRENT,
                        SummaryMetadataEnricher.SummaryType.NEXT),
                """
                        请为以下文档生成一个精炼的摘要，要求不超过100字。摘要应：
                        1. 准确概括文档的核心主题和关键论点
                        2. 突出最重要的发现、结论或建议
                        3. 避免细节和例子，专注于主要观点
                        4. 保持语言简洁、专业、连贯
                        5. 除了摘要不要返回其他内容

                        文档内容：
                        {context_str}
                        """,
                MetadataMode.ALL);
    }

    @Bean
    public KeywordMetadataEnricher keywordMetadataEnricher(ChatModel chatModel) {
        return KeywordMetadataEnricher.builder(chatModel)
                .keywordsTemplate(
                        PromptTemplate.builder()
                                .template("""
                                        请为下面的文档内容生成3个最具代表性和检索价值的关键词。要求：
                                        1. 关键词应准确反映文档的核心主题和关键概念
                                        2. 优先选择专业术语、实体名称和核心概念
                                        3. 避免过于宽泛或常见的词语
                                        4. 关键词之间用英文逗号分隔，不要添加任何其他文字
                                        5. 除了关键词不要返回其他内容

                                        文档内容：
                                        {context_str}
                                        """)
                                .build())
                .build();
    }

    @Bean
    @Primary
    public DocumentTransformer documentTransformer(
            TextSplitter textSplitter,
            SummaryMetadataEnricher summaryMetadataEnricher,
            KeywordMetadataEnricher keywordMetadataEnricher) {
        return documents -> keywordMetadataEnricher.apply(
                summaryMetadataEnricher.apply(
                        textSplitter.apply(documents)
                )
        );
    }
}
