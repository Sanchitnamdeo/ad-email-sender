package com.example.ademailsender.service;

import com.example.ademailsender.model.AdTemplate;
import com.example.ademailsender.model.CampaignSettings;
import com.example.ademailsender.model.Recipient;
import com.example.ademailsender.repository.AdTemplateRepository;
import com.example.ademailsender.repository.CampaignSettingsRepository;
import com.example.ademailsender.repository.RecipientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class CampaignSchedulerService {

    private final CampaignSettingsRepository settingsRepository;
    private final RecipientRepository recipientRepository;
    private final AdTemplateRepository adTemplateRepository;
    private final EmailService emailService;

    private final Random random = new Random();

    @Scheduled(fixedDelayString = "${campaign.check-interval-ms:30000}")
    @Transactional
    public void tick() {
        CampaignSettings settings = settingsRepository.findById(1L).orElse(null);
        if (settings == null || !settings.isSchedulerEnabled()) {
            return;
        }

        // 0. Check Max Email Limit (if > 0)
        if (settings.getMaxEmailsToSend() > 0
                && settings.getEmailsSentCount() >= settings.getMaxEmailsToSend()) {
            settings.setSchedulerEnabled(false);
            settingsRepository.save(settings);
            log.info("Reached max limit of {} emails. Auto-stopping scheduler.", settings.getMaxEmailsToSend());
            return;
        }

        LocalDateTime now = LocalDateTime.now();

        // 1. Global pacing
        if (settings.getLastSentAt() != null) {
            long minutesSinceLast = ChronoUnit.MINUTES.between(settings.getLastSentAt(), now);
            if (minutesSinceLast < settings.getSendGapMinutes()) {
                return;
            }
        }

        // 2. Find eligible recipients
        LocalDateTime cooldownCutoff = now.minusHours(settings.getRecipientCooldownHours());
        List<Recipient> eligible = recipientRepository
                .findBySubscribedTrueAndLastEmailSentAtIsNullOrSubscribedTrueAndLastEmailSentAtBeforeOrderByLastEmailSentAtAsc(
                        cooldownCutoff);

        if (eligible.isEmpty()) {
            return;
        }

        // 3. Pick ONE recipient and ONE active ad
        Recipient recipient = eligible.get(0);
        List<AdTemplate> activeAds = adTemplateRepository.findByActiveTrue();
        if (activeAds.isEmpty()) {
            log.warn("No active ad templates available - skipping this tick.");
            return;
        }
        AdTemplate ad = activeAds.get(random.nextInt(activeAds.size()));

        // 4. Send email
        emailService.sendAdEmail(recipient.getEmail(), ad);

        // 5. Update bookkeeping & counter
        recipient.setLastEmailSentAt(now);
        recipientRepository.save(recipient);

        settings.setLastSentAt(now);
        settings.setEmailsSentCount(settings.getEmailsSentCount() + 1);

        // Auto-stop right away if we just hit the limit
        if (settings.getMaxEmailsToSend() > 0
                && settings.getEmailsSentCount() >= settings.getMaxEmailsToSend()) {
            settings.setSchedulerEnabled(false);
            log.info("Sent final email ({}/{}). Scheduler turned OFF.",
                    settings.getEmailsSentCount(), settings.getMaxEmailsToSend());
        }

        settingsRepository.save(settings);
        log.info("Auto-forwarded ad '{}' to {} (Sent: {})",
                ad.getTitle(), recipient.getEmail(), settings.getEmailsSentCount());
    }
}