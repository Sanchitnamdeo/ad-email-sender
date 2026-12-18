package com.example.ademailsender.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "campaign_settings")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CampaignSettings {

    @Id
    private Long id = 1L;

    // master on/off switch for the automatic scheduler
    private boolean schedulerEnabled = false;

    // minimum minutes between any two outgoing emails overall
    private int sendGapMinutes = 5;

    // minimum hours before the SAME recipient can receive another ad
    private int recipientCooldownHours = 24;

    // max total emails to send before auto-stopping (0 = unlimited)
    private int maxEmailsToSend = 0;

    // how many emails have been sent in the current campaign
    private int emailsSentCount = 0;

    // bookkeeping: when the last email was actually sent
    private LocalDateTime lastSentAt;
}