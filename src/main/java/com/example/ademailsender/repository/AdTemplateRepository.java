package com.example.ademailsender.repository;

import com.example.ademailsender.model.AdTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AdTemplateRepository extends JpaRepository<AdTemplate, Long> {
    List<AdTemplate> findByActiveTrue();
}
