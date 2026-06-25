package com.avinash.spring_ai_support_bot;

import jakarta.annotation.PostConstruct;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RagIngestionService {

    private final VectorStore vectorStore;

    @Value("classpath:store-policies.md")
    private Resource policiesResource;

    public RagIngestionService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @PostConstruct
    public void ingest() {
        System.out.println("Starting document ingestion...");
        TextReader textReader = new TextReader(policiesResource);
        textReader.getCustomMetadata().put("filename", "store-policies.md");

        TokenTextSplitter splitter = new TokenTextSplitter();
        List<Document> documents = splitter.split(textReader.get());
        
        vectorStore.accept(documents);
        System.out.println("Successfully ingested " + documents.size() + " document chunks into vector store.");
    }
}
