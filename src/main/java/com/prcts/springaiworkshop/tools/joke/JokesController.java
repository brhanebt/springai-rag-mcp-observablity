package com.prcts.springaiworkshop.tools.joke;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/jokes")
public class JokesController {

    private final ChatClient chatClient;
    private final JokesTools jokesTools = new JokesTools();

    public JokesController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping("/chat")
    public String chat(@RequestParam String prompt) {
        return chatClient.prompt()
                .system("""
                        You are a fun and witty jokes assistant.
                        You fetch and present jokes in an entertaining way.
                        When presenting jokes, format them clearly and add a fun reaction.
                        """)
                .user(prompt)
                .tools(jokesTools)
                .call()
                .content();
    }

    @GetMapping("/random")
    public String randomJoke() {
        return chatClient.prompt()
                .system("You are a fun jokes assistant. Present the joke entertainingly.")
                .user("Tell me a random joke")
                .tools(jokesTools)
                .call()
                .content();
    }

    @GetMapping("/{id}")
    public String jokeById(@PathVariable int id) {
        return chatClient.prompt()
                .system("You are a fun jokes assistant. Present the joke entertainingly.")
                .user("Get me the joke with id " + id)
                .tools(jokesTools)
                .call()
                .content();
    }
}
