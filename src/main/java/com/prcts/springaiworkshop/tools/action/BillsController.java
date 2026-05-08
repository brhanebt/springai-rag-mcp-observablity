package com.prcts.springaiworkshop.tools.action;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/bills")
public class BillsController {

    private final ChatClient chatClient;
    private final BillsManagementTools billsTools = new BillsManagementTools();

    public BillsController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping("/chat")
    public String chat(@RequestParam String prompt) {
        return chatClient.prompt()
                .system("""
                        You are a smart bills and expenses management assistant.
                        You help users create, track, update, and manage their bills.
                        When creating bills, use these defaults for missing information:
                        - Currency: USD
                        - Recurring: false
                        - Recurrence interval: NONE
                        - Due date: the 1st of next month if not specified
                        - Notes: null
                        Never ask for missing fields, always use defaults and confirm what was assumed.
                        When listing bills, format them in a readable way.
                        """)
                .user(prompt)
                .tools(billsTools)
                .call()
                .content();
    }
}
