package com.prcts.springaiworkshop.evaluation;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.google.genai.GoogleGenAiChatOptions;
//import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.stereotype.Service;

@Service
public class ReviewSystem {

    private final ChatClient chatClient;


    public ReviewSystem(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder
                .defaultOptions(
//                        OllamaChatOptions.builder().temperature(0.1d).build()
                        GoogleGenAiChatOptions.builder().temperature(0.1d).build()
                )
                .build();
    }

    public Sentiment classifySentiment(String feedback) {
        return chatClient.prompt()
                .system("""
                        Classify the sentiment of the given text as either Positive, Negative, or Neutral only.
                        """)
                .user(feedback)
                .call()
                .entity(Sentiment.class);
    }
}
