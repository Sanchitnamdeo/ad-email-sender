package com.example.ademailsender;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableAsync
public class AdEmailSenderApplication {
    public static void main(String[] args) {
        SpringApplication.run(AdEmailSenderApplication.class, args);
    }
}
