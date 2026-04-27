package com.kattus.MuuMe.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "messages")
public class Message {

    @Id
    @Column(name = "message_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /* ===== FOREIGN KEYS ===== */

    @ManyToOne
    @JoinColumn(name = "chat_id", referencedColumnName = "chat_id")
    private Chat chat;

    @ManyToOne
    @JoinColumn(name = "sender_id", referencedColumnName = "contact_id")
    private Contact contact;

    /* ======================== */

    private String content;

    @Column(name = "time_sent")
    private Timestamp timeSent;

    @Column(name = "is_sent")
    private boolean beenSent;

    @Column(name = "is_seen")
    private boolean beenSeen;
}
