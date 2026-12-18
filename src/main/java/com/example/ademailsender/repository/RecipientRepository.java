package com.example.ademailsender.repository;

import com.example.ademailsender.model.Recipient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RecipientRepository extends JpaRepository<Recipient, Long> {

    Optional<Recipient> findByEmailIgnoreCase(String email);

    List<Recipient> findBySubscribedTrue();

    // Candidates eligible right now: subscribed AND (never emailed OR last email older than cutoff)
    // Ordered oldest-first so everyone gets a turn before anyone repeats (round robin).
    // Note: "IsNull" does not consume a method parameter, so only ONE parameter (cutoff) is needed here.
    List<Recipient> findBySubscribedTrueAndLastEmailSentAtIsNullOrSubscribedTrueAndLastEmailSentAtBeforeOrderByLastEmailSentAtAsc(
            LocalDateTime cutoff);
}
