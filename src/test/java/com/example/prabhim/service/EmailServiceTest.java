package com.example.prabhim.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

class EmailServiceTest {

    @Test
    void resolveSenderAddressFallsBackToAuthenticatedSmtpUsername() {
        EmailService service = new EmailService(mock(JavaMailSender.class));
        ReflectionTestUtils.setField(service, "smtpUsername", "mailer@prabhimtechnologies.in");
        ReflectionTestUtils.setField(service, "fromEmail", "noreply@fit.prabhimtechnologies.in");

        assertEquals("mailer@prabhimtechnologies.in", service.resolveSenderAddress());
    }

    @Test
    void resolveSenderAddressReturnsNullWhenNoAuthorizedMailboxConfigured() {
        EmailService service = new EmailService(mock(JavaMailSender.class));
        ReflectionTestUtils.setField(service, "smtpUsername", "");
        ReflectionTestUtils.setField(service, "fromEmail", "");

        assertNull(service.resolveSenderAddress());
    }

    @Test
    void sendOtpEmailUsesAuthorizedSenderAndDispatchesViaJavaMailSender() throws Exception {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        MimeMessage mimeMessage = new MimeMessage((Session) null);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        EmailService service = new EmailService(mailSender);
        ReflectionTestUtils.setField(service, "smtpHost", "smtp.example.com");
        ReflectionTestUtils.setField(service, "smtpUsername", "auth@prabhimtechnologies.in");
        ReflectionTestUtils.setField(service, "fromEmail", "auth@prabhimtechnologies.in");
        ReflectionTestUtils.setField(service, "fromName", "PrabhimFit");

        service.sendOtpEmail("user@example.com", "123456", "password_reset");

        verify(mailSender).send(mimeMessage);
        InternetAddress from = (InternetAddress) mimeMessage.getFrom()[0];
        assertEquals("auth@prabhimtechnologies.in", from.getAddress());
    }

    @Test
    void sendOtpEmailSkipsWhenSmtpHostIsMissing() {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        EmailService service = new EmailService(mailSender);
        ReflectionTestUtils.setField(service, "smtpHost", "");
        ReflectionTestUtils.setField(service, "smtpUsername", "auth@prabhimtechnologies.in");
        ReflectionTestUtils.setField(service, "fromEmail", "auth@prabhimtechnologies.in");

        service.sendOtpEmail("user@example.com", "123456", "registration");

        verify(mailSender, never()).send(any(MimeMessage.class));
    }
}
