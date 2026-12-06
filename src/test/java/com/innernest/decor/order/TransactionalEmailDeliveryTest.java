package com.innernest.decor.order;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;

import java.util.Optional;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;

class TransactionalEmailDeliveryTest {
  @Test
  void smtpFailureIsRecordedAndDoesNotEscapeIntoFinancialWorkflow() {
    TransactionalEmailEventRepository repository = mock(TransactionalEmailEventRepository.class);
    JavaMailSender sender = mock(JavaMailSender.class);
    TransactionalEmailEvent event = new TransactionalEmailEvent("REFUND_PROCESSED:1", "REFUND_PROCESSED",
        "customer@example.com", "Refund processed", "Safe customer message", "<p>Safe customer message</p>");
    when(repository.findById(1L)).thenReturn(Optional.of(event));
    when(sender.createMimeMessage()).thenReturn(new MimeMessage((Session) null));
    doThrow(new MailSendException("SMTP unavailable")).when(sender).send(any(MimeMessage.class));

    TransactionalEmailDelivery delivery = new TransactionalEmailDelivery(repository, sender, true, "team@example.com");
    assertDoesNotThrow(() -> delivery.deliver(1L));
    assertEquals(TransactionalEmailStatus.FAILED, event.getDeliveryStatus());
    assertEquals("Email delivery failed", event.getLastError());
  }
}
