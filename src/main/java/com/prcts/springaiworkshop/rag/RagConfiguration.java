package com.prcts.springaiworkshop.rag;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.io.File;
import java.nio.file.Path;

@Configuration
public class RagConfiguration {

    private static final Logger logger = LoggerFactory.getLogger(RagConfiguration.class);
    private final String vectorStoreName = "vectorstore.json";

    @Value("classpath:data/models.json")
    private Resource models;

    @Bean
    SimpleVectorStore simpleVectorStore(EmbeddingModel embeddingModel) {
        var simpleVectorStore = SimpleVectorStore
                .builder(embeddingModel)
                .build();
        File vectorStoreFile = getVectorStoreFile();
        if (vectorStoreFile.exists()){
            logger.info("Loading existing vector store from: {}", vectorStoreFile.getAbsolutePath());
            simpleVectorStore.load(vectorStoreFile);
        } else{
            logger.info("Creating new vector store and saving to : {}", vectorStoreFile.getAbsolutePath());

            TextReader textReader = new TextReader(models);
            textReader.getCustomMetadata().put("filename","models.txt");
            var documents = textReader.get();
            var tokenTextSplitter = TokenTextSplitter.builder().build();
            simpleVectorStore.add(tokenTextSplitter.apply(documents));
            simpleVectorStore.save(vectorStoreFile);

        }
        return simpleVectorStore;
    }

    private File getVectorStoreFile() {
        // Use the same directory as the models.json resource
        try {
            String resourcePath = models.getFile().getParent();
            String absolutePath = resourcePath + "/" + vectorStoreName;
            logger.info("Vector store file path: {}", absolutePath);
            return new File(absolutePath);
        } catch (Exception e) {
            // Fallback to temp directory if resource path fails
            String tempPath = System.getProperty("java.io.tmpdir") + vectorStoreName;
            logger.info("Using temp directory for vector store: {}", tempPath);
            return new File(tempPath);
        }
    }
}
