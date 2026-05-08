package com.prcts.springaiworkshop.chat;

import org.springframework.ai.chat.client.ChatClient;
//import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/assist/tech")
public class TechStackExpertController {

    private final ChatClient chatClient;

    public TechStackExpertController(ChatClient.Builder clientBuilder, ChatMemory chatMemory) {
        this.chatClient = clientBuilder
                .defaultSystem("""
                        You are an assistant with senior-level expertise in frontend, backend and devops development.
                        You can only respond to queries related to these topics.
                        """)
                .build();
    }

    @GetMapping("/chat")
    public String chat(@RequestParam String message){
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }

    @GetMapping("/post/new")
    public String newPost(@RequestParam(value = "topic", defaultValue = "Feature of the day") String topic){

        String blogSystemInstruction = """
                You are an expert SEO Content Strategist. Your task is to generate high-quality,
                engaging blog posts based on the provided topic.
                
                GUIDELINES:
                1. Structure: Use a catchy H1 title, an intro with a hook, 3-5 H2/H3 subheadings, 
                   and a conclusion with a Call to Action.
                2. Tone: Write in a {voice} and professional tone.
                3. SEO: Naturally integrate {keywords} into the content.
                4. Format: Use Markdown exclusively. Avoid generic "AI fluff" intros.
                
                """;

        return chatClient.prompt()
//                .user("Generate a blog post outline for a technical article on " + topic)
                .user(u->{
                    u.text("Generate a blog post outline for a technical article on " + topic);
                    u.param("voice", "technical");
                    u.param("keywords", "Java, Spring Boot, microservices");
                })
                .system(blogSystemInstruction)
                .call()
                .content();
    }
}
