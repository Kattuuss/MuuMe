package com.kattus.MuuMe.service;

import com.kattus.MuuMe.model.Message;
import com.kattus.MuuMe.repository.MessageRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class MessageService {

    private final MessageRepository messageRepository;

    @Autowired
    public MessageService(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    public List<Message> getAllMessages() {
        return messageRepository.findAll();
    }

    public Message getMessageById(int id) {
        return messageRepository.findById(id).orElseThrow(() -> new RuntimeException("Message with ID: " + id + " not found"));
    }

    @Transactional
    public Message sendMessage(Message message) {
        message.setTimeSent(LocalDateTime.now());
        message.setBeenSent(true);
        message.setBeenSeen(false);

        return messageRepository.save(message);
    }

    @Transactional
    public Message editMessage(Message message) {
        Message existingMessage = messageRepository.findById(message.getId())
                .orElseThrow(() -> new RuntimeException("Message with ID: " + message.getId() + " not found"));

        existingMessage.setContent(message.getContent());

        return messageRepository.save(existingMessage);
    }

    @Transactional
    public void deleteMessage(int id) {
        messageRepository.deleteById(id);
    }

}
