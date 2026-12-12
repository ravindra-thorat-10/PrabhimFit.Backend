package com.example.prabhim.config;

import org.mockito.Mockito;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import com.example.prabhim.service.EmailService;

@Configuration
public class TestMailConfig {

    /**
     * Provide a primary Mockito mock for EmailService across automated tests
     * so tests never attempt outbound SMTP connections.
     */
    @Bean
    @Primary
    public EmailService emailService() {
        return Mockito.mock(EmailService.class);
    }
}
