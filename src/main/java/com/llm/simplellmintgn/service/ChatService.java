package com.llm.simplellmintgn.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final ChatClient chatClient;
    public ChatService(ChatClient.Builder builder) {
        this.chatClient = builder.defaultSystem("""
                                   You are a banking operations assistant.
                
                                   Provide concise and clear answers
                                   related to banking and payments.
                
                                   Do not invent transaction details.
                
                                   If you do not know the answer,
                                   clearly state that you do not know.
                                   """).build();
    }
    public String chat(String message) {

        ChatResponse response = this.chatClient
                .prompt()
                .user(message)
                .call()
                .chatResponse();

        String content = response.getResult()
                .getOutput()
                .getText();

        System.out.println("Metadata: " + response.getMetadata());
        System.out.println("Usage: " + response.getMetadata().getUsage());
        System.out.println("Content: [" + content + "]");

        return content;
    }
}
