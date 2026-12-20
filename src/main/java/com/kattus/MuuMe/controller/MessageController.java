package com.kattus.MuuMe.controller;

import com.kattus.MuuMe.model.Message;
import com.kattus.MuuMe.service.MessageService;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @GetMapping("/messages")
    public ResponseEntity<List<Message>> getAllMessages() {
        return new ResponseEntity<>(messageService.getAllMessages(), HttpStatus.OK);
    }

    @GetMapping("/messages/{id}")
    public ResponseEntity<Message> getMessageById(@PathVariable int id) {
        return new ResponseEntity<>(messageService.getMessageById(id), HttpStatus.OK);
    }

    @PostMapping("/messages")
    public ResponseEntity<String> sendMessage(@RequestBody Message message) {
        Message sentMessage = messageService.sendMessage(message);

        if (sentMessage != null) {
            return new ResponseEntity<>("Message sent successfully", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Message could not be sent", HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/messages/{id}")
    public ResponseEntity<String> editMessage(@PathVariable int id, @RequestBody Message message) {
        message.setId(id);
        Message updatedMessage = messageService.editMessage(message);

        if(updatedMessage != null) {
            return new ResponseEntity<>("Message updated successfully", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Message not found", HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/messages/{id}")
    public ResponseEntity<String> deleteMessage(@PathVariable int id) {
        Message message = messageService.getMessageById(id);

        if(message != null) {
            messageService.deleteMessage(id);
            return new ResponseEntity<>("Message deleted successfully", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Failed to delete the message", HttpStatus.BAD_REQUEST);
        }
    }
}
