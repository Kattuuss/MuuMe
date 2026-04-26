package com.kattus.MuuMe.controller;

import com.kattus.MuuMe.model.Contact;
import com.kattus.MuuMe.service.ContactService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ContactController {

    ContactService contactService;

    @Autowired
    public ContactController (ContactService contactService) {
        this.contactService = contactService;
    }

    @RequestMapping("/contacts")
    public List<Contact> getAllContacts() {
        return contactService.getAllContacts();
    }

    @RequestMapping("/contacts/{id}")
    public Contact getContactById(@PathVariable int id) {
        return contactService.getContactById(id);
    }

    @PostMapping("/contacts")
    public void addContact(@RequestBody Contact contact) {
        contactService.addContact(contact);
    }

    @PutMapping("/contacts")
    public void updateContact(@RequestBody Contact contact) {
        contactService.updateContact(contact);
    }

    @DeleteMapping("/contacts/{id}")
    public void deleteContact(int id) {
        contactService.deleteContact(id);
    }
}
