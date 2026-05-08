package com.prcts.springaiworkshop.tools.datetime;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tools/datetime")
public class GeezDateTimeController {

    private final ChatClient chatClient;

    public GeezDateTimeController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder
                .build();
    }

    @RequestMapping("/geez")
    public String getGeezDateTime(String prompt) {
        return chatClient.prompt()
                .user(prompt)
                .tools(new DateTimeTools())
                .call()
                .content();
    }
}
