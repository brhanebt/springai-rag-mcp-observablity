package com.prcts.springaiworkshop.rag;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/rag")
public class ModelsController {

    private final ChatClient chatClient;

    public ModelsController(ChatClient.Builder clientBuilder, VectorStore vectorStore) {
        this.chatClient = clientBuilder
                .defaultAdvisors(QuestionAnswerAdvisor
                        .builder(vectorStore)
                        .build())
                .build();
    }

    @GetMapping("/models")
    public Models getModels(@RequestParam String provider){
        var prompt = """
                Give me the list of models from {company} and their context windows"
                """;
        return chatClient.prompt()
                .user(p->{
                    p.text(prompt);
                    p.param("company", provider);
                })
                .call()
                .entity(Models.class);
    }
}
