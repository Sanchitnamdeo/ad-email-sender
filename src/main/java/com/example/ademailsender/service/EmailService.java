package com.example.ademailsender.service;

import com.example.ademailsender.model.AdTemplate;
import com.example.ademailsender.model.EmailLog;
import com.example.ademailsender.repository.EmailLogRepository;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final EmailLogRepository emailLogRepository;

    private static final Pattern BASE64_IMG_PATTERN =
            Pattern.compile("src=[\"'](data:(image/[a-zA-Z0-9.+-]+);base64,([^\"']+))[\"']");

    /**
     * Sends a single ad email to a single recipient and records the outcome in the log.
     * Automatically converts Base64 gallery images into inline CID attachments so Gmail displays them.
     */
    public void sendAdEmail(String recipientEmail, AdTemplate ad) {
        EmailLog emailLog = new EmailLog();
        emailLog.setRecipientEmail(recipientEmail);
        emailLog.setAdTitle(ad.getTitle());
        emailLog.setSubject(ad.getSubject());
        emailLog.setSentAt(LocalDateTime.now());

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(recipientEmail);
            helper.setSubject(ad.getSubject());

            String body = ad.getBody() != null ? ad.getBody() : "";
            Map<String, InlineImage> inlineImages = new LinkedHashMap<>();
            Matcher matcher = BASE64_IMG_PATTERN.matcher(body);
            StringBuffer updatedBody = new StringBuffer();
            int index = 0;

            while (matcher.find()) {
                String mimeType = matcher.group(2);
                String base64Data = matcher.group(3);
                String contentId = "poster_" + index++;

                byte[] imageBytes = Base64.getDecoder().decode(base64Data);
                inlineImages.put(contentId, new InlineImage(imageBytes, mimeType));
                matcher.appendReplacement(updatedBody, Matcher.quoteReplacement("src=\"cid:" + contentId + "\""));
            }
            matcher.appendTail(updatedBody);

            // Set HTML body BEFORE adding inline attachments
            helper.setText(updatedBody.toString(), true);

            for (Map.Entry<String, InlineImage> entry : inlineImages.entrySet()) {
                InlineImage img = entry.getValue();
                helper.addInline(entry.getKey(), new ByteArrayResource(img.bytes()), img.mimeType());
            }

            mailSender.send(message);

            emailLog.setStatus("SUCCESS");
        } catch (Exception ex) {
            emailLog.setStatus("FAILED");
            emailLog.setErrorMessage(ex.getMessage());
            log.warn("Failed to send ad email to {}: {}", recipientEmail, ex.getMessage());
        } finally {
            emailLogRepository.save(emailLog);
        }
    }

    private record InlineImage(byte[] bytes, String mimeType) {}
}