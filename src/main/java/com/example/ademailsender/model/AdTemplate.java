package com.example.ademailsender.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ad_template")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String subject;

    @Lob
    @Column(nullable = false)
    private String body; // HTML or plain text body

    private boolean active = true;
}
