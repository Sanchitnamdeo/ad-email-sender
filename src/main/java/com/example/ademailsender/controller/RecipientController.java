package com.example.ademailsender.controller;

import com.example.ademailsender.model.Recipient;
import com.example.ademailsender.repository.RecipientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/recipients")
@RequiredArgsConstructor
public class RecipientController {

    private final RecipientRepository recipientRepository;

    @GetMapping
    public List<Recipient> listAll() {
        return recipientRepository.findAll();
    }

    @PostMapping
    public Recipient add(@RequestBody Recipient recipient) {
        Optional<Recipient> existing = recipientRepository.findByEmailIgnoreCase(recipient.getEmail());
        if (existing.isPresent()) {
            throw new RuntimeException("This email is already in the recipient list.");
        }
        recipient.setId(null);
        recipient.setSubscribed(true);
        recipient.setLastEmailSentAt(null);
        return recipientRepository.save(recipient);
    }

    @PutMapping("/{id}/toggle-subscription")
    public Recipient toggleSubscription(@PathVariable Long id) {
        Recipient r = recipientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recipient not found: " + id));
        r.setSubscribed(!r.isSubscribed());
        return recipientRepository.save(r);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        recipientRepository.deleteById(id);
    }
}
