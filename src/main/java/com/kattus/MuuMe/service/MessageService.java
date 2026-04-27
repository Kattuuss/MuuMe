package com.kattus.MuuMe.service;

import com.kattus.MuuMe.model.Message;
import com.kattus.MuuMe.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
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
        return messageRepository.findById(id).orElse(new Message());
    }

    public Message sendMessage(Message message) {
        return messageRepository.save(message);
    }

    public Message editMessage(Message message) {
        return messageRepository.save(message);
    }

    public void deleteMessage(int id) {
        messageRepository.deleteById(id);
    }

}
