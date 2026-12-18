package com.example.ademailsender.repository;

import com.example.ademailsender.model.CampaignSettings;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CampaignSettingsRepository extends JpaRepository<CampaignSettings, Long> {
}
