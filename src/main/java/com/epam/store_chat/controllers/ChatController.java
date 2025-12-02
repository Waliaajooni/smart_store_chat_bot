package com.epam.store_chat.controllers;

import com.epam.store_chat.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class ChatController {

    @Autowired
    ChatService chatService;

    @GetMapping("/chat")
    public ResponseEntity<Map<String,List<Object>>> getQueryResponse(@RequestParam String query) {
        return ResponseEntity.ok(chatService.extractResponse(query));
    }

    @GetMapping("/chat1")
    public ResponseEntity<Map<String,List<Object>>> getQueryResponse1(@RequestParam String query) {
        return ResponseEntity.ok(chatService.extractResponse1(query));
    }
}
