package com.kattus.MuuMe.service;

import com.kattus.MuuMe.model.Contact;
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

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
public class ContactServiceIT {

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
    @Autowired private ContactRepository contactRepository;
    @Autowired private ContactService contactService;

    // Cleans DB to make every test independent
    @BeforeEach
    void setUpPostgres() {
        contactRepository.deleteAll();
    }

    @Test
    @DisplayName("Show all contacts")
    void getAllContactsTest() {
        // Prepares objects with test data
        Contact contact1 = new Contact();
        contact1.setName("A");
        Contact contact2 = new Contact();
        contact2.setName("B");
        Contact contact3 = new Contact();
        contact3.setName("C");

        // Calls the service that tests the project logic
        contactService.addContact(contact1);
        contactService.addContact(contact2);
        contactService.addContact(contact3);

        // Asks the database for the data to ensure it was stored properly
        List<Contact> storedContacts = contactRepository.findAll();
        assertThat(storedContacts)
                .as("At least one contact should match names")
                .isNotNull()
                .extracting(Contact::getName)
                .contains("B");
    }

    @Test
    @DisplayName("Show contact by its ID")
    void getContactByIdTest() {
        // Prepares objects with test data
        Contact contact1 = new Contact();
        contact1.setName("A");
        Contact contact2 = new Contact();
        contact2.setName("B");
        Contact contact3 = new Contact();
        contact3.setName("C");

        // Calls the service that tests the project logic
        contactService.addContact(contact1);
        Contact addedContact2 = contactService.addContact(contact2);
        contactService.addContact(contact3);

        Integer expectedId = addedContact2.getId();
        String expectedName = addedContact2.getName();

        // Asks the database for the data to ensure it was stored properly
        Contact dbContact = contactRepository.findById(expectedId).orElse(null);
        assertThat(dbContact)
                .as("Contact must match ID and name in the database")
                .isNotNull()
                .returns(expectedName, Contact::getName);
    }

    @Test
    @Transactional
    @DisplayName("Add contact")
    void addContactTest() {
        // Prepares objects with test data
        Contact contact = new Contact();
        contact.setName("A");

        // Calls the service that tests the project logic
        Contact addedContact = contactService.addContact(contact);
        Integer expectedId = addedContact.getId();

        // Asks the database for the data to ensure it was stored properly
        Contact storedContact = contactRepository.findById(expectedId).orElse(null);
        assertThat(storedContact)
                .as("Contact must be in the database")
                .isNotNull()
                .returns("A", Contact::getName);
    }

    @Test
    @Transactional
    @DisplayName("Update contact")
    void updateContactTest() {
        // Prepares objects with test data
        Contact originalContact = new Contact();
        originalContact.setName("A");

        // Calls the service that tests the project logic
        Contact addedContact = contactService.addContact(originalContact);
        Integer expectedId = addedContact.getId();

        Contact updatedContact = new Contact();
        updatedContact.setId(expectedId);
        updatedContact.setName("K");
        contactService.updateContact(updatedContact);

        // Asks the database for the data to ensure it was stored properly
        Contact storedContact = contactRepository.findById(expectedId).orElse(null);
        assertThat(storedContact)
                .as("Contact must match the changes")
                .returns("K", Contact::getName);
    }

    @Test
    @Transactional
    @DisplayName("Delete contact")
    void deleteContactTest() {
        // Prepares objects with test data
        Contact contact = new Contact();
        contact.setName("A");

        // Calls the service that tests the project logic
        Contact addedContact = contactService.addContact(contact);
        Integer expectedId = addedContact.getId();

        contactService.deleteContact(expectedId);

        // Asks the database for the data to ensure it was stored properly
        Contact storedContact = contactRepository.findById(expectedId).orElse(null);
        assertThat(storedContact)
                .as("Contact should not exist")
                .isNull();
    }
}
