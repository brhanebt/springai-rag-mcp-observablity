package com.prcts.springaiworkshop.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
//import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class AppConfiguration {

    @Bean
    @Primary
    public ChatClient googleAiChatClient(GoogleGenAiChatModel chatModel){
        return ChatClient.create(chatModel);
    }

    @Bean
    public ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                .maxMessages(20)
                .build();
    }

//    @Bean
//    public ChatClient ollamaAiChatClient(OllamaChatModel chatModel){
//        return ChatClient.create(chatModel);
//    }


//    @Bean
//    public ChatClient openAiChatClient(OpenAiChatModel chatModel){
//        return ChatClient.create(chatModel);
//    }
}
