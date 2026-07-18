package com.kattus.MuuMe.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "chats")
public class Chat {

    @Id
    @Column(name = "chat_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "creation_time")
    private LocalDateTime creationTime = LocalDateTime.now();

    /* ===== FOREIGN KEYS ===== */

    @OneToMany(mappedBy = "chat", cascade = CascadeType.ALL)
    private List<ChatParticipant> chatParticipants;

    /* ======================== */

}
