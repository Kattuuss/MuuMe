package com.kattus.MuuMe.controller;

import com.kattus.MuuMe.model.Chat;
import com.kattus.MuuMe.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@CrossOrigin
@RequestMapping("/")
public class ChatController {

    private final ChatService chatService;

    @Autowired
    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/chats")
    public ResponseEntity<List<Chat>> getAllChats() {
        return new ResponseEntity<>(chatService.getAllChats(), HttpStatus.OK);
    }

    @GetMapping("/chats/{id}")
    public ResponseEntity<Chat> getChatById(@PathVariable int id) {
        return new ResponseEntity<>(chatService.getChatById(id), HttpStatus.OK);
    }

    @PostMapping("/chats")
    public ResponseEntity<String> startChat(@RequestBody Chat chat) {
        Chat startedChat = chatService.startChat(chat);

        if (startedChat != null) {
            return new ResponseEntity<>("Chat successfully started", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Chat failed to start", HttpStatus.BAD_REQUEST);
        }

    }

    @PutMapping("/chats/{id}")
    public ResponseEntity<String> updateChat(@PathVariable int id, @RequestBody Chat chat) {
        chat.setId(id);
        Chat updatedChat = chatService.updateChat(chat);

        if (updatedChat != null) {
            return new ResponseEntity<>("Chat updated", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Failed to update", HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/chats/{id}")
    public ResponseEntity<String> deleteChat(@PathVariable int id) {
        Chat chat = chatService.getChatById(id);

        if (chat != null) {
            chatService.deleteChat(id);
            return new ResponseEntity<>("Chat deleted", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Chat not found", HttpStatus.NOT_FOUND);
        }
    }

}
