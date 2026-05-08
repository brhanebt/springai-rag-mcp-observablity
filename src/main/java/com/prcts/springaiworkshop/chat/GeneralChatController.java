package com.prcts.springaiworkshop.chat;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/general")
public class GeneralChatController {
    Logger log = LoggerFactory.getLogger(GeneralChatController.class);
    private final ChatClient chatClient;

    public GeneralChatController(ChatClient.Builder clientBuilder, ChatMemory chatMemory) {
        this.chatClient = clientBuilder
                .defaultAdvisors(MessageChatMemoryAdvisor
                        .builder(chatMemory)
                        .build()
                )
                .build();
    }

    @GetMapping("/chat")
    public String chat(String message) {
        log.info("Message: {}", message);
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }
}
