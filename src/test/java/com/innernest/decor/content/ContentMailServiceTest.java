package com.innernest.decor.content;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.innernest.decor.mail.ProfessionalEmailTemplate;
import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.javamail.JavaMailSender;

class ContentMailServiceTest {
  @Test
  void contactSendsBrandedTeamNotificationAndSenderConfirmation() throws Exception {
    JavaMailSender sender = mock(JavaMailSender.class);
    when(sender.createMimeMessage()).thenAnswer(invocation -> new MimeMessage((Session) null));
    ContentMailService service = new ContentMailService(sender, true, "innernestofficial@gmail.com",
        "innernestofficial@gmail.com", "https://www.innernestdecor.com", new ProfessionalEmailTemplate());
    ArgumentCaptor<MimeMessage[]> messages = ArgumentCaptor.forClass(MimeMessage[].class);

    service.sendContactEmails("Asha", "asha@example.com", "I need help");

    verify(sender).send(messages.capture());
    assertEquals(2, messages.getValue().length);
    assertEquals("innernestofficial@gmail.com", messages.getValue()[0].getRecipients(Message.RecipientType.TO)[0].toString());
    assertEquals("asha@example.com", messages.getValue()[0].getReplyTo()[0].toString());
    assertEquals("asha@example.com", messages.getValue()[1].getRecipients(Message.RecipientType.TO)[0].toString());
    assertTrue(messages.getValue()[1].getContentType().startsWith("multipart/"));
  }

  @Test
  void disabledMailDoesNotContactSmtpServer() {
    JavaMailSender sender = mock(JavaMailSender.class);
    ContentMailService service = new ContentMailService(sender, false, "innernestofficial@gmail.com",
        "innernestofficial@gmail.com", "https://www.innernestdecor.com", new ProfessionalEmailTemplate());

    service.sendContactEmails("Asha", "asha@example.com", "I need help");

    verify(sender, never()).send(any(MimeMessage[].class));
  }
}
