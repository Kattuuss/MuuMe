package com.kattus.MuuMe.model;

import jakarta.persistence.*;
import jdk.jfr.Name;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "contact_contact")
public class ContactContact {

    @Id
    @Column(name = "contact_contact_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /* ===== FOREIGN KEYS ===== */

    @ManyToOne
    @JoinColumn(name = "sender_id", referencedColumnName = "contact_id")
    private Contact senderContact;

    @ManyToOne
    @JoinColumn(name = "receiver_id", referencedColumnName = "contact_id")
    private Contact receiverContact;

    /* ======================== */

    @Column(name = "petition_date")
    private LocalDateTime petitionDate;

    private String status;

}
