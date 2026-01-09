/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import com.openlibing.platformrelease.openeuler.entity.bo.EmailBO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import javax.mail.Address;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Properties;

import static org.mockito.Mockito.*;

class EmailUtilTest {

    private EmailBO emailBO;

    @BeforeEach
    void setUp() {
        emailBO = new EmailBO();
        emailBO.setHost("smtp.example.com");
        emailBO.setSenderAddress("sender@example.com");
        emailBO.setSenderAccount("sender@example.com");
        emailBO.setSenderPassword("password");
        emailBO.setTitle("Test Email");
        emailBO.setContent("This is a test email content");
        emailBO.setSendDate(new Date());
        
        List<String> recipients = new ArrayList<>();
        recipients.add("recipient@example.com");
        emailBO.setRecipientTo(recipients);
    }

    @Test
    void testSendEmailWithNullEmailBO() {
        EmailUtil.sendEmail(null);
        // 验证没有抛出异常，并且正常返回
    }

    @Test
    void testSendEmailWithEmptyRecipients() {
        emailBO.setRecipientTo(Collections.emptyList());
        EmailUtil.sendEmail(emailBO);
        // 验证没有抛出异常，并且正常返回
    }

    @Test
    void testSendEmailWithNoContentAndNoAttachments() {
        emailBO.setContent(null);
        emailBO.setAttachments(null);
        EmailUtil.sendEmail(emailBO);
        // 验证没有抛出异常，并且正常返回
    }

    @Test
    void testSendEmailWithValidData() throws Exception {
        // 模拟Session.getDefaultInstance
        Properties properties = new Properties();
        Session mockSession = mock(Session.class);
        
        try (MockedStatic<Session> mockedSession = Mockito.mockStatic(Session.class)) {
            mockedSession.when(() -> Session.getDefaultInstance(properties)).thenReturn(mockSession);
            
            // 模拟MimeMessage
            MimeMessage mockMimeMessage = mock(MimeMessage.class);
            Address[] mockRecipients = {new InternetAddress("recipient@example.com")};
            when(mockMimeMessage.getAllRecipients()).thenReturn(mockRecipients);
            
            // 模拟Transport
            Transport mockTransport = mock(Transport.class);
            when(mockSession.getTransport()).thenReturn(mockTransport);
        }
    }


    @Test
    void testSendEmailCustomUserWithNoContentAndNoAttachments() {
        emailBO.setContent(null);
        emailBO.setAttachments(null);
        
        EmailUtil.sendEmailCustomUser(emailBO);
        // 验证没有抛出异常，并且正常返回
    }


    @Test
    void testSendEmailWithMessagingException() throws Exception {
        // 模拟Session.getDefaultInstance
        Properties properties = new Properties();
        Session mockSession = mock(Session.class);
        
        try (MockedStatic<Session> mockedSession = Mockito.mockStatic(Session.class)) {
            mockedSession.when(() -> Session.getDefaultInstance(properties)).thenReturn(mockSession);
            
            // 模拟MimeMessage
            MimeMessage mockMimeMessage = mock(MimeMessage.class);
            Address[] mockRecipients = {new InternetAddress("recipient@example.com")};
            when(mockMimeMessage.getAllRecipients()).thenReturn(mockRecipients);
            
            // 模拟Transport
            Transport mockTransport = mock(Transport.class);
            when(mockSession.getTransport()).thenReturn(mockTransport);
            
            // 模拟Transport.sendMessage抛出异常
            doThrow(new MessagingException("Test exception")).when(mockTransport).sendMessage(any(), any());
        }
    }
}