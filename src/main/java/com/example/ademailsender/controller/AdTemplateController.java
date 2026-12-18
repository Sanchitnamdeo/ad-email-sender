package com.example.ademailsender.controller;

import com.example.ademailsender.model.AdTemplate;
import com.example.ademailsender.repository.AdTemplateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/templates")
@RequiredArgsConstructor
public class AdTemplateController {

    private final AdTemplateRepository adTemplateRepository;

    @GetMapping
    public List<AdTemplate> listAll() {
        return adTemplateRepository.findAll();
    }

    @PostMapping
    public AdTemplate create(@RequestBody AdTemplate template) {
        template.setId(null);
        if (!template.isActive()) {
            template.setActive(true);
        }
        return adTemplateRepository.save(template);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        adTemplateRepository.deleteById(id);
    }

    @PutMapping("/{id}/toggle")
    public AdTemplate toggleActive(@PathVariable Long id) {
        AdTemplate t = adTemplateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Template not found: " + id));
        t.setActive(!t.isActive());
        return adTemplateRepository.save(t);
    }
}
