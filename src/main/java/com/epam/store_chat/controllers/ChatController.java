package com.epam.store_chat.controllers;

import com.epam.store_chat.model.Product;
import com.epam.store_chat.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class ChatController {

    @Autowired
    ChatService chatService;

    @GetMapping("/chat")
    public ResponseEntity<List<Product>> getQueryResponse(@RequestParam String query) {
        return ResponseEntity.ok(chatService.extractQueryResponse(query));
    }
}
