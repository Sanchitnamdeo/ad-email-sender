package com.example.ademailsender.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "recipient")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Recipient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    private String name;

    // true = will receive scheduled ads; false = opted out / paused
    private boolean subscribed = true;

    // when this recipient last received an ad email (used for cooldown check)
    private LocalDateTime lastEmailSentAt;
}
