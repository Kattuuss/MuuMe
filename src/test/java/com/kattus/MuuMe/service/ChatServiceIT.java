package com.kattus.MuuMe.service;

import com.kattus.MuuMe.model.Chat;
import com.kattus.MuuMe.model.ChatParticipant;
import com.kattus.MuuMe.model.Contact;
import com.kattus.MuuMe.repository.ChatRepository;
import com.kattus.MuuMe.repository.ContactRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
public class ChatServiceIT {

    // Creates a new temporal Postgres database with the given credentials using Docker
    // By using static, Docker and the DB will only have to be initialized once and not
    // one for each test
    @Container
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:17-alpine")
                    .withDatabaseName("test_db")
                    .withUsername("test_user")
                    .withPassword("test_password");

    // Allows access to the database via the credentials established on "application.properties"
    // Using '::' the method executes in a lazy way avoiding null values by executing before
    // the Docker instance is completed
    @DynamicPropertySource
    static void postgresProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    // Due to the lack of constructor injection on JUnit, its replacement is using
    // autowired tags
    @Autowired ChatRepository chatRepository;
    @Autowired ContactRepository contactRepository;
    @Autowired ChatService chatService;

    // "Template" of contacts for every test
    private List<Contact> savedContacts = new ArrayList<>();

    // Cleans DB to make every test independent and generates default contacts
    // and first removes all saved (maybe modified) contacts to add 6 new contacts later
    @BeforeEach
    void setUpPostgres() {
        chatRepository.deleteAll();
        contactRepository.deleteAll();

        savedContacts.clear();
        for (int i = 1; i <= 6; i++) {
            Contact contact = new Contact();
            contact.setName("Contact " + i);
            savedContacts.add(contactRepository.save(contact));
        }
    }

    // Function that acts as a constructor to reduce redundant code
    private ChatParticipant createParticipant(Contact contact, Chat chat) {
        ChatParticipant chatParticipant = new ChatParticipant();
        chatParticipant.setContact(contact);
        chatParticipant.setChat(chat);
        return chatParticipant;
    }

    @Test
    @DisplayName("Show all chats")
    void getAllChatsTest() {
        // Prepares objects with test data
        Chat chat1 = new Chat();
        Chat chat2 = new Chat();
        Chat chat3 = new Chat();

        List<ChatParticipant> participants1 = List.of(
                createParticipant(savedContacts.get(0), chat1),
                createParticipant(savedContacts.get(1), chat1)
        );
        chat1.setChatParticipants(participants1);

        List<ChatParticipant> participants2 = List.of(
                createParticipant(savedContacts.get(2), chat2),
                createParticipant(savedContacts.get(3), chat2)
        );
        chat2.setChatParticipants(participants2);

        List<ChatParticipant> participants3 = List.of(
                createParticipant(savedContacts.get(4), chat3),
                createParticipant(savedContacts.get(5), chat3)
        );
        chat3.setChatParticipants(participants3);

        // Calls the service that tests the project logic
        chatService.startChat(chat1);
        chatService.startChat(chat2);
        chatService.startChat(chat3);

        // Asks the database for the data to ensure it was stored properly
        List<Chat> storedChats = chatRepository.findAll();
        assertThat(storedChats)
                .isNotNull()
                .hasSize(3);
    }

    @Test
    @DisplayName("Show chat by ID")
    void getChatByIdTest() {
        // Prepares objects with test data
        Chat chat = new Chat();
        List<ChatParticipant> participants = List.of(
                createParticipant(savedContacts.get(0), chat),
                createParticipant(savedContacts.get(1), chat)
        );
        chat.setChatParticipants(participants);

        // Calls the service that tests the project logic
        Chat startedChat = chatService.startChat(chat);
        Integer expectedId = startedChat.getId();

        // Asks the database for the data to ensure it was stored properly
        Chat storedChat = chatRepository.findById(expectedId).orElse(null);
        assertThat(storedChat)
                .isNotNull()
                .returns(expectedId, Chat::getId);
    }

    @Test
    @Transactional
    @DisplayName("Update chat")
    void updateChatTest() {
        // Prepares objects with test data
        Chat chat = new Chat();
        List<ChatParticipant> chatParticipants = new ArrayList<>();
        chatParticipants.add(createParticipant(savedContacts.get(0), chat)); // Adds index 0 = "Contact 1"
        chatParticipants.add(createParticipant(savedContacts.get(1), chat)); // Adds index 1 = "Contact 2"
        chat.setChatParticipants(chatParticipants);

        // Calls the service that tests the project logic
        Chat startedChat = chatService.startChat(chat);
        Integer expectedId = startedChat.getId();

        // Creates "Contact 3" with index 2
        ChatParticipant newChatParticipant = createParticipant(savedContacts.get(2), startedChat);

        // Adds index 2 = "Contact 3"
        startedChat.getChatParticipants().add(newChatParticipant);

        // Removes index 1 = "Contact 2"
        startedChat.getChatParticipants().removeIf(p -> p.getContact().getId().equals(savedContacts.get(1).getId()));

        // Currently there is index 0 and 2 = "Contact 1" and "Contact 3"
        chatService.updateChat(startedChat);

        // Asks the database for the data to ensure it was stored properly
        Chat storedChat = chatRepository.findById(expectedId).orElse(null);
        assertThat(storedChat)
                .isNotNull();

        assertThat(storedChat.getChatParticipants())
                .hasSize(2)
                .extracting(p -> p.getContact().getName())
                .containsExactlyInAnyOrder("Contact 1", "Contact 3");
    }

    @Test
    @Transactional
    @DisplayName("Delete chat")
    void deleteChatTest() {
        // Prepares objects with test data
        Chat chat1 = new Chat();
        Chat chat2 = new Chat();
        Chat chat3 = new Chat();

        List<ChatParticipant> participants1 = List.of(
                createParticipant(savedContacts.get(0), chat1),
                createParticipant(savedContacts.get(1), chat1)
        );
        chat1.setChatParticipants(participants1);

        List<ChatParticipant> participants2 = List.of(
                createParticipant(savedContacts.get(2), chat2),
                createParticipant(savedContacts.get(3), chat2)
        );
        chat2.setChatParticipants(participants2);

        List<ChatParticipant> participants3 = List.of(
                createParticipant(savedContacts.get(4), chat3),
                createParticipant(savedContacts.get(5), chat3)
        );
        chat3.setChatParticipants(participants3);

        // Calls the service that tests the project logic
        chatService.startChat(chat1);
        Chat startedChat = chatService.startChat(chat2);
        Integer expectedId = startedChat.getId();
        chatService.startChat(chat3);

        List<Chat> startedChats = chatRepository.findAll();
        assertThat(startedChats)
                .isNotNull()
                .hasSize(3);

        chatService.deleteChat(expectedId);

        // Asks the database for the data to ensure it was stored properly
        List<Chat> storedChats = chatRepository.findAll();
        assertThat(storedChats)
                .isNotNull()
                .hasSize(2);
    }
}
