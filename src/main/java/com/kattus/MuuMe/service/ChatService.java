package com.kattus.MuuMe.service;

import com.kattus.MuuMe.model.Chat;
import com.kattus.MuuMe.repository.ChatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatService {

    private final ChatRepository chatRepository;

    @Autowired
    public ChatService(ChatRepository chatRepository) {
        this.chatRepository = chatRepository;
    }

    public List<Chat> getAllChats() {
        return chatRepository.findAll();
    }

    public Chat getChatById(int id) {
        return chatRepository.findById(id).orElse(new Chat());
    }

    public Chat startChat(Chat chat) {
        return chatRepository.save(chat);
    }

    public void deleteChat(int id) {
        chatRepository.deleteById(id);
    }

}
