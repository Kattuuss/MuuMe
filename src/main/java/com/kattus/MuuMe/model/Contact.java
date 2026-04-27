package com.kattus.MuuMe.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "contacts")
public class Contact {

    @Id
    @Column(name = "contact_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    /* ===== FOREIGN KEYS ===== */

    @OneToMany(mappedBy = "senderContact", cascade = CascadeType.ALL)
    private List<ContactContact> sentPetitions;

    @OneToMany(mappedBy = "receiverContact", cascade = CascadeType.ALL)
    private List<ContactContact> receivedPetitions;

    @OneToMany(mappedBy = "contact")
    private List<ChatParticipant> chatParticipants;

    /* ======================== */

}
