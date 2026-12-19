package com.example.ademailsender.service;

import com.example.ademailsender.model.AdTemplate;
import com.example.ademailsender.model.EmailLog;
import com.example.ademailsender.repository.EmailLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final EmailLogRepository emailLogRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    private static final String BREVO_API_URL = "https://api.brevo.com/v3/smtp/email";

    @Value("${BREVO_API_KEY:}")
    private String brevoApiKey;

    @Value("${BREVO_SENDER_EMAIL:}")
    private String senderEmail;

    @Value("${BREVO_SENDER_NAME:Ad Email Sender}")
    private String senderName;

    /**
     * Sends a single ad email via Brevo HTTP API (port 443) and records the outcome in the log.
     */
    public void sendAdEmail(String recipientEmail, AdTemplate ad) {
        EmailLog emailLog = new EmailLog();
        emailLog.setRecipientEmail(recipientEmail);
        emailLog.setAdTitle(ad.getTitle());
        emailLog.setSubject(ad.getSubject());
        emailLog.setSentAt(LocalDateTime.now());

        try {
            if (brevoApiKey == null || brevoApiKey.isBlank()) {
                throw new IllegalStateException("BREVO_API_KEY is missing in environment variables");
            }
            if (senderEmail == null || senderEmail.isBlank()) {
                throw new IllegalStateException("BREVO_SENDER_EMAIL is missing in environment variables");
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("api-key", brevoApiKey.trim());

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("sender", Map.of(
                    "name", senderName,
                    "email", senderEmail.trim()
            ));
            body.put("to", List.of(Map.of("email", recipientEmail)));
            body.put("subject", ad.getSubject() != null ? ad.getSubject() : "");
            body.put("htmlContent", ad.getBody() != null ? ad.getBody() : "");

            HttpEntity> request = new HttpEntity<>(body, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(BREVO_API_URL, request, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                emailLog.setStatus("SUCCESS");
                log.info("Ad email sent via Brevo API to {}", recipientEmail);
            } else {
                emailLog.setStatus("FAILED");
                emailLog.setErrorMessage("Brevo returned status: " + response.getStatusCode());
                log.warn("Failed to send ad email to {}: Brevo status {}", recipientEmail, response.getStatusCode());
            }
        } catch (Exception ex) {
            emailLog.setStatus("FAILED");
            emailLog.setErrorMessage(ex.getMessage());
            log.warn("Failed to send ad email to {}: {}", recipientEmail, ex.getMessage());
        } finally {
            emailLogRepository.save(emailLog);
        }
    }
}