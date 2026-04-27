package com.kattus.MuuMe.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "chat_participants")
public class ChatParticipant {

    @Id
    @Column(name = "chat_participant_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /* ===== FOREIGN KEYS ===== */

    @ManyToOne
    @JoinColumn(name = "chat_id", referencedColumnName = "chat_id")
    private Chat chat;

    @ManyToOne
    @JoinColumn(name = "contact_id", referencedColumnName = "contact_id")
    private Contact contact;

    /* ======================== */

}
