package com.kattus.MuuMe.service;

import com.kattus.MuuMe.model.Message;
import com.kattus.MuuMe.repository.MessageRepository;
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

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

@SpringBootTest
@Testcontainers
public class MessageServiceIT {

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
    static void postgresProperties (DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    // Due to the lack of constructor injection on JUnit, its replacement is using
    // autowired tags
    @Autowired private MessageRepository messageRepository;
    @Autowired private MessageService messageService;

    // Cleans DB to make every test independent
    @BeforeEach
    void setUpPostgres() {
        messageRepository.deleteAll();
    }

    @Test
    @DisplayName("Get all messages")
    void getAllMessagesTest() {
        // Prepares objects with test data
        Message message1 = new Message();
        message1.setContent("This is the first test message");
        Message message2 = new Message();
        message2.setContent("This is the 2nd test message");
        Message message3 = new Message();
        message3.setContent("This is the third test message");

        // Calls the service that tests the project logic
        messageService.sendMessage(message1);
        messageService.sendMessage(message2);
        messageService.sendMessage(message3);

        // Asks the database for the data to ensure it was stored properly
        List<Message> storedMessages = messageRepository.findAll();
        assertThat(storedMessages)
                .isNotNull()
                .hasSize(3)
                .extracting(Message::getContent)
                .containsExactlyInAnyOrder("This is the first test message",
                        "This is the third test message", "This is the 2nd test message");
    }

    @Test
    @DisplayName("Get message by ID")
    void getAllMessagesByIdTest() {
        // Prepares objects with test data
        Message message1 = new Message();
        message1.setContent("Message ID: 1");
        Message message2 = new Message();
        message2.setContent("Message ID: 2");
        Message message3 = new Message();
        message3.setContent("Message ID: 3");

        // Calls the service that tests the project logic
        messageService.sendMessage(message1);
        Message sentMessage2 = messageService.sendMessage(message2);
        messageService.sendMessage(message3);

        Integer expectedId = sentMessage2.getId();

        // Asks the database for the data to ensure it was stored properly
        Message storedMessage = messageRepository.findById(expectedId).orElse(null);
        assertThat(storedMessage)
                .as("Message must match the same ID")
                .isNotNull()
                .returns(expectedId, Message::getId);
    }

    @Test
    @Transactional
    @DisplayName("Send message")
    void sendMessageTest() {
        // Prepares objects with test data
        LocalDateTime localDateTime = LocalDateTime.now();
        Message message = new Message();
        String content = "This is an example message";
        message.setContent(content);

        // Calls the service that tests the project logic
        Message sendedMessage = messageService.sendMessage(message);
        Integer expectedId = sendedMessage.getId();

        // Asks the database for the data to ensure it was stored properly
        Message storedMessage = messageRepository.findById(expectedId).orElse(null);
        assertThat(storedMessage)
                .isNotNull()
                .returns(expectedId, Message::getId)
                .returns(content, Message::getContent)
                .returns(true, Message::isBeenSent)
                .returns(false, Message::isBeenSeen);

        assertThat(storedMessage.getTimeSent())
                .isNotNull()
                .isCloseTo(localDateTime, within(1, ChronoUnit.SECONDS));
    }

    @Test
    @Transactional
    @DisplayName("Update message")
    void updateMessageTest() {
        // Prepares objects with test data
        Message message = new Message();
        message.setContent("Message not updated");

        // Calls the service that tests the project logic
        Message sentMessage = messageService.sendMessage(message);
        Integer expectedId = sentMessage.getId();

        Message updatedMessage = new Message();
        updatedMessage.setId(expectedId);
        String content = "Message updated";
        updatedMessage.setContent(content);
        messageService.editMessage(updatedMessage);

        // Asks the database for the data to ensure it was stored properly
        Message storedMessage = messageRepository.findById(expectedId).orElse(null);
        assertThat(storedMessage)
                .isNotNull()
                .returns(content, Message::getContent);
    }

    @Test
    @Transactional
    @DisplayName("Delete message")
    void deleteMessageTest() {
        // Prepares objects with test data
        Message message = new Message();
        message.setContent("This message does exist");

        // Calls the service that tests the project logic
        Message sentMessage = messageService.sendMessage(message);
        Integer expectedId = sentMessage.getId();

        messageService.deleteMessage(expectedId);

        // Asks the database for the data to ensure it was stored properly
        Message storedMessage = messageRepository.findById(expectedId).orElse(null);
        assertThat(storedMessage)
                .as("Message should not exist in the database")
                .isNull();
    }
}
