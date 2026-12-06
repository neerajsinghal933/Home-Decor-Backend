package com.innernest.decor.content;

import com.innernest.decor.mail.ProfessionalEmailTemplate;
import com.innernest.decor.mail.ProfessionalEmailTemplate.Detail;
import com.innernest.decor.mail.ProfessionalEmailTemplate.RenderedEmail;
import jakarta.mail.internet.MimeMessage;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class ContentMailService {
  private static final Logger log = LoggerFactory.getLogger(ContentMailService.class);

  private final JavaMailSender sender;
  private final boolean enabled;
  private final String from;
  private final String contactTo;
  private final String frontendUrl;
  private final ProfessionalEmailTemplate template;

  ContentMailService(JavaMailSender sender,
                     @Value("${app.mail.enabled:false}") boolean enabled,
                     @Value("${app.mail.from:innernestofficial@gmail.com}") String from,
                     @Value("${app.mail.contact-to:innernestofficial@gmail.com}") String contactTo,
                     @Value("${app.frontend-url:https://www.innernestdecor.com}") String frontendUrl,
                     ProfessionalEmailTemplate template) {
    this.sender = sender;
    this.enabled = enabled;
    this.from = from;
    this.contactTo = contactTo;
    this.frontendUrl = frontendUrl;
    this.template = template;
  }

  public void sendContactEmails(String name, String email, String body) {
    if (!enabled) {
      log.info("Contact email delivery is disabled; message from {} was stored only", email);
      return;
    }

    RenderedEmail teamBody = template.render("New customer message", "A customer has contacted Inner Nest Decor.",
        "Hello Inner Nest team,", List.of("A customer submitted a message through the website."),
        List.of(new Detail("Customer", name), new Detail("Email", email), new Detail("Message", body)),
        null, null, "Reply directly to this email to respond to the customer.");
    RenderedEmail confirmationBody = template.render("We received your message", "Thanks for contacting Inner Nest Decor.",
        "Hi " + name + ",", List.of("Thank you for getting in touch. Our team has received your message and will reply as soon as possible."),
        List.of(new Detail("Your message", body)), null, null,
        "You can reply to this email if you would like to add anything else.");
    send(message(contactTo, "New contact message from " + name, teamBody, email),
        message(email, "We received your message — Inner Nest Decor", confirmationBody, null));
  }

  public void sendSubscriptionConfirmation(String name, String email) {
    if (!enabled) return;
    RenderedEmail content = template.render("Welcome to Inner Nest", "You are now subscribed to Inner Nest Decor updates.",
        "Hi " + name + ",", List.of("You’re subscribed. We’ll keep you inspired with new arrivals, thoughtfully curated collections and occasional special updates."),
        List.of(), "Explore the collection", frontendUrl + "/#shop",
        "We respect your inbox and will only send updates worth opening.");
    send(message(email, "Welcome to Inner Nest Decor", content, null));
  }

  private MimeMessage message(String to, String subject, RenderedEmail content, String replyTo) {
    try {
      MimeMessage message = sender.createMimeMessage();
      MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
      helper.setFrom(from, "Inner Nest Decor");
      helper.setTo(to);
      helper.setSubject(subject);
      if (replyTo != null) helper.setReplyTo(replyTo);
      helper.setText(content.plainText(), content.html());
      message.saveChanges();
      return message;
    } catch (Exception exception) {
      throw new IllegalStateException("Could not prepare email", exception);
    }
  }

  private void send(MimeMessage... messages) {
    try {
      sender.send(messages);
    } catch (MailException exception) {
      log.error("Email delivery failed", exception);
      throw exception;
    }
  }
}
