package com.prcts.springaiworkshop.output;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/planner")
public class ActivityPlanner {
    private final ChatClient chatClient;

    public ActivityPlanner(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("""
                        You are a helpful assistant that helps plan a day.
                        Respond with fields 'morning', 'afternoon', 'evening'
                        """).
                build();
    }

    @GetMapping("/unstructured")
    public String planDay(String message){
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }

    @GetMapping("/structured")
    public Itinerary planDayStructured(String message){
        return chatClient.prompt()
                .user(message)
                .call()
                .entity(Itinerary.class);
    }

}
