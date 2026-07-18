package com.kattus.MuuMe.service;

import com.kattus.MuuMe.model.Chat;
import com.kattus.MuuMe.model.Contact;
import com.kattus.MuuMe.repository.ChatRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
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

    @Transactional
    public Chat startChat(Chat chat) {
        return chatRepository.save(chat);
    }

    @Transactional
    public Chat updateChat(Chat chat) {
        Chat existingChat = chatRepository.findById(chat.getId())
                .orElseThrow(() -> new RuntimeException("Chat with ID: " + chat.getId() + " not found"));

        chat.setChatParticipants(existingChat.getChatParticipants());

        return chatRepository.save(existingChat);
    }

    @Transactional
    public void deleteChat(int id) {
        chatRepository.deleteById(id);
    }

}
