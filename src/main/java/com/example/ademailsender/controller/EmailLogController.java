package com.example.ademailsender.controller;

import com.example.ademailsender.model.EmailLog;
import com.example.ademailsender.repository.EmailLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
public class EmailLogController {

    private final EmailLogRepository emailLogRepository;

    @GetMapping
    public List<EmailLog> listAll() {
        return emailLogRepository.findAllByOrderBySentAtDesc();
    }
}
