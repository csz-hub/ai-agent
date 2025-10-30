package com.example.rag;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.document.DocumentTransformer;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@Component
@Slf4j
public class DocumentLoader {
    private final ResourcePatternResolver resourcePatternResolver;

    private final DocumentTransformer documentTransformer;

    private final VectorStore vectorStore;

    public DocumentLoader(ResourcePatternResolver resourcePatternResolver,
                          @Qualifier("textSplitter") DocumentTransformer documentTransformer,
                          VectorStore vectorStore) {
        this.resourcePatternResolver = resourcePatternResolver;
        this.documentTransformer = documentTransformer;
        this.vectorStore = vectorStore;
        new Thread(this::addDocuments).start();
    }

    public void addDocuments(){
        try {
            Resource[] resources = resourcePatternResolver.getResources("classpath:document/*.md");
            for (Resource resource : resources) {
                MarkdownDocumentReader reader = new MarkdownDocumentReader(resource, MarkdownDocumentReaderConfig.defaultConfig());
                List<Document> documents = reader.read();
                List<Document> transformed = documentTransformer.transform(documents);
                log.info("Transformed {} documents", transformed.size());
                vectorStore.add(transformed);
            }
        } catch (IOException e) {
            log.error("markdown文档加载失败。", e);
        }
    }
}
