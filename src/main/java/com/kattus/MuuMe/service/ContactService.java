package com.kattus.MuuMe.service;

import com.kattus.MuuMe.model.Contact;
import com.kattus.MuuMe.model.Message;
import com.kattus.MuuMe.repository.ContactRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class ContactService {

    private final ContactRepository contactRepository;

    @Autowired
    public ContactService (ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    public List<Contact> getAllContacts() {
        return contactRepository.findAll();
    }

    public Contact getContactById(int id) {
        return contactRepository.findById(id).orElseThrow(() -> new RuntimeException("Contact with ID: " + id + " not found"));
    }

    @Transactional
    public Contact addContact(Contact contact) {
        return contactRepository.save(contact);
    }

    @Transactional
    public Contact updateContact(Contact contact) {
        Contact existingContact = contactRepository.findById(contact.getId())
                .orElseThrow(() -> new RuntimeException("Contact with ID: " + contact.getId() + " not found"));

        contact.setName(existingContact.getName());

        return contactRepository.save(existingContact);
    }

    @Transactional
    public void deleteContact(int id) {
        contactRepository.deleteById(id);
    }

}
