package com.innernest.decor.mail;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.innernest.decor.mail.ProfessionalEmailTemplate.Detail;
import java.util.List;
import org.junit.jupiter.api.Test;

class ProfessionalEmailTemplateTest {
  @Test
  void rendersResponsiveBrandingAndEscapesCustomerContent() {
    ProfessionalEmailTemplate.RenderedEmail email = new ProfessionalEmailTemplate().render(
        "Request received", "We have your request.", "Hi Asha,",
        List.of("We’ll review this shortly."), List.of(new Detail("Message", "<script>alert('x')</script>\nSecond line")),
        "View order", "https://example.com/orders?ref=1&source=email", "Keep this reference handy.");

    assertTrue(email.html().contains("Inner Nest"));
    assertTrue(email.html().contains("viewport"));
    assertTrue(email.html().contains("&lt;script&gt;alert(&#39;x&#39;)&lt;/script&gt;<br>Second line"));
    assertTrue(email.html().contains("ref=1&amp;source=email"));
    assertFalse(email.html().contains("<script>"));
    assertTrue(email.plainText().contains("Message: <script>alert('x')</script>"));
  }
}
