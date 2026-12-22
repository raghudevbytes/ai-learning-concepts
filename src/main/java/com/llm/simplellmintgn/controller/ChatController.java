package com.llm.simplellmintgn.controller;

import com.llm.simplellmintgn.model.ChatResponse;
import com.llm.simplellmintgn.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/chat")
public class ChatController {
    @Autowired
    ChatService chatService;

    @PostMapping
    public ResponseEntity<ChatResponse> chat(@RequestBody @Valid String message) {
        return ResponseEntity.ok(new ChatResponse(chatService.chat(message)));
    }
}
