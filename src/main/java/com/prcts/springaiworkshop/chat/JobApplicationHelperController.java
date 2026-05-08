package com.prcts.springaiworkshop.chat;

import org.springframework.ai.chat.client.ChatClient;
//import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/assist/job")
public class JobApplicationHelperController {

    private final ChatClient chatClient;

    public JobApplicationHelperController(ChatClient.Builder builder, ChatMemory chatMemory) {
        this.chatClient = builder
                .defaultAdvisors(MessageChatMemoryAdvisor
                        .builder(chatMemory)
                        .build())
                .build();
    }

//    public JobApplicationHelperController(OllamaChatModel ollamaChatModel) throws IOException {
//        this.chatClient = ChatClient.create(ollamaChatModel);
//    }

    @GetMapping("/chat")
    public String chat(@RequestParam("message") String message){
        String systemInstruction = """ 
                                You are a professional cover letter writer. 
                                Use the provided Resume and Job Description to write a tailored, persuasive cover letter.
                                """;

        String userPrompt = """
                RESUME CONTENT:
                {resumeText}
                
                JOB DESCRIPTION:
                {jobDescription}
                
                INSTRUCTIONS: 
                Write a 300-word cover letter highlighting specific skills from 
                the resume that match the job requirements.
                """;
        return chatClient.prompt()
                .system(systemInstruction)
                .user(message)
                .call()
                .content();
    }
}
