package com.example.ademailsender.service;

import com.example.ademailsender.model.AdTemplate;
import com.example.ademailsender.model.CampaignSettings;
import com.example.ademailsender.repository.AdTemplateRepository;
import com.example.ademailsender.repository.CampaignSettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final AdTemplateRepository adTemplateRepository;
    private final CampaignSettingsRepository settingsRepository;

    @Value("${campaign.default-send-gap-minutes:5}")
    private int defaultSendGapMinutes;

    @Value("${campaign.default-recipient-cooldown-hours:24}")
    private int defaultCooldownHours;

    @Override
    public void run(String... args) {
        if (adTemplateRepository.count() == 0) {
            adTemplateRepository.save(new AdTemplate(null, "Summer Sale",
                    "☀️ Summer Sale - Up to 40% Off!",
                    "<h2>Summer Sale is here!</h2><p>Enjoy up to <b>40% off</b> on our best-selling products. Limited time only.</p>",
                    true));

            adTemplateRepository.save(new AdTemplate(null, "New Product Launch",
                    "🚀 Introducing Our Newest Product",
                    "<h2>Something new just dropped!</h2><p>Check out our latest product built just for you.</p>",
                    true));

            adTemplateRepository.save(new AdTemplate(null, "Loyalty Rewards",
                    "🎁 A Reward For Being Our Customer",
                    "<h2>Thank you for being with us!</h2><p>Here's an exclusive reward just for our loyal customers.</p>",
                    true));

            adTemplateRepository.save(new AdTemplate(null, "Weekend Special",
                    "🔥 Weekend Special - Don't Miss Out",
                    "<h2>Weekend Special Offer</h2><p>This weekend only - grab our special offer before it's gone.</p>",
                    true));
        }

        if (settingsRepository.count() == 0) {
            CampaignSettings settings = new CampaignSettings();
            settings.setId(1L);
            settings.setSchedulerEnabled(false); // starts OFF - user turns it on from the UI
            settings.setSendGapMinutes(defaultSendGapMinutes);
            settings.setRecipientCooldownHours(defaultCooldownHours);
            settingsRepository.save(settings);
        }
    }
}
