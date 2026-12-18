package com.example.ademailsender.controller;

import com.example.ademailsender.model.CampaignSettings;
import com.example.ademailsender.repository.CampaignSettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/settings")
@RequiredArgsConstructor
public class CampaignSettingsController {

    private final CampaignSettingsRepository settingsRepository;

    @GetMapping
    public CampaignSettings get() {
        return settingsRepository.findById(1L).orElseThrow();
    }

    @PutMapping
    public CampaignSettings update(@RequestBody CampaignSettings incoming) {
        CampaignSettings current = settingsRepository.findById(1L).orElseThrow();
        current.setSchedulerEnabled(incoming.isSchedulerEnabled());

        // Safety floors: enforce a sane minimum gap/cooldown so the UI can't be used to spam.
        current.setSendGapMinutes(Math.max(1, incoming.getSendGapMinutes()));
        current.setRecipientCooldownHours(Math.max(1, incoming.getRecipientCooldownHours()));

        return settingsRepository.save(current);
    }
}
