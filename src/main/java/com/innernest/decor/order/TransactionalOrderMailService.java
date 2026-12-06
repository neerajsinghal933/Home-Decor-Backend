package com.innernest.decor.order;

import com.innernest.decor.mail.ProfessionalEmailTemplate;
import com.innernest.decor.mail.ProfessionalEmailTemplate.Detail;
import com.innernest.decor.mail.ProfessionalEmailTemplate.RenderedEmail;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
public class TransactionalOrderMailService {
  private final TransactionalEmailEventRepository events;
  private final ApplicationEventPublisher publisher;
  private final String adminEmail;
  private final String frontendUrl;
  private final ProfessionalEmailTemplate template;

  TransactionalOrderMailService(TransactionalEmailEventRepository events, ApplicationEventPublisher publisher,
      @Value("${app.mail.contact-to:innernestofficial@gmail.com}") String adminEmail,
      @Value("${app.frontend-url:https://www.innernestdecor.com}") String frontendUrl,
      ProfessionalEmailTemplate template) {
    this.events = events; this.publisher = publisher; this.adminEmail = adminEmail; this.frontendUrl = frontendUrl; this.template = template;
  }

  public void orderConfirmed(Order order) {
    String items = order.getItems().stream().map(i -> i.getProductName() + " × " + i.getQty()).reduce((a, b) -> a + "\n" + b).orElse("—");
    queue("ORDER_CONFIRMED:" + order.getOrderNumber(), "ORDER_CONFIRMED", order.getCustomerEmail(),
        "Order confirmed - Inner Nest #" + order.getOrderNumber(),
        customerEmail("Your order is confirmed", "Order #" + order.getOrderNumber() + " is confirmed.", order,
            List.of("Thank you for your order. Your payment was successful, and we’re now preparing your pieces."),
            List.of(new Detail("Order", "#" + order.getOrderNumber()), new Detail("Order date", String.valueOf(order.getCreatedAt())),
                new Detail("Items", items), new Detail("Total", money(order.getTotal())), new Detail("Payment", "Paid")),
            "View your order", frontendUrl + "/#orders", "We’ll keep you updated as your order progresses."));
  }

  public void paymentFailed(RazorpayPaymentAttempt attempt) {
    queue("PAYMENT_FAILED:" + attempt.getReceipt(), "PAYMENT_FAILED", attempt.getCustomerEmail(),
        "Payment unsuccessful - Inner Nest", template.render("We couldn’t confirm your payment", "Your cart is safe and ready when you are.",
            "Hi " + attempt.getCustomerName() + ",", List.of("We couldn’t confirm your payment. No order was placed, and the items in your cart are still available."),
            List.of(new Detail("Amount", money(attempt.getTotal())), new Detail("Checkout reference", attempt.getReceipt())),
            "Return to checkout", frontendUrl + "/#checkout", "You can safely retry your payment. If the issue continues, contact us and include the checkout reference above."));
  }

  public void requestSubmitted(OrderServiceRequest request) {
    String label = request.getType() == OrderRequestType.CANCELLATION ? "cancellation" : "return / refund";
    Order order = request.getOrder();
    queue(request.getType() + "_REQUESTED:" + request.getId(), request.getType() + "_REQUESTED", order.getCustomerEmail(),
        capitalize(label) + " request received - Inner Nest #" + order.getOrderNumber(),
        customerEmail("Request received", "We’re reviewing your " + label + " request.", order,
            List.of("We received your " + label + " request. Our team will review it and keep you updated."),
            List.of(new Detail("Order", "#" + order.getOrderNumber()), new Detail("Request", capitalize(label)), new Detail("Reason", request.getReason())),
            "View your orders", frontendUrl + "/#orders", "There’s no need to submit another request while this one is under review."));
    queue("ADMIN_" + request.getType() + "_REQUESTED:" + request.getId(), "ADMIN_REQUEST", adminEmail,
        "New " + label + " request - #" + order.getOrderNumber(),
        adminEmail("New " + capitalize(label) + " request", "A customer request is ready for review.",
            List.of("A customer submitted a " + label + " request."),
            List.of(new Detail("Order", "#" + order.getOrderNumber()), new Detail("Customer", order.getCustomerName()),
                new Detail("Email", order.getCustomerEmail()), new Detail("Amount", money(order.getTotal())), new Detail("Reason", request.getReason())),
            "Open admin dashboard", frontendUrl + "/#admin", "Review the request before taking action."));
  }

  public void requestRejected(OrderServiceRequest request) {
    Order order = request.getOrder();
    String label = request.getType() == OrderRequestType.CANCELLATION ? "Cancellation" : "Return";
    queue(request.getType() + "_REJECTED:" + request.getId(), request.getType() + "_REJECTED", order.getCustomerEmail(),
        label + " request update - Inner Nest #" + order.getOrderNumber(),
        customerEmail(label + " request update", "An update about order #" + order.getOrderNumber() + ".", order,
            List.of("After reviewing your request, we’re unable to approve it at this time."),
            List.of(new Detail("Order", "#" + order.getOrderNumber()),
                new Detail("Reason", request.getAdminNote() == null ? "Please contact us if you need more information." : request.getAdminNote())),
            "View your orders", frontendUrl + "/#orders", "Reply to this email if you need help or would like us to clarify this decision."));
  }

  public void requestApproved(OrderServiceRequest request) {
    Order order = request.getOrder();
    String label = request.getType() == OrderRequestType.CANCELLATION ? "Cancellation" : "Return";
    queue(request.getType() + "_APPROVED:" + request.getId(), request.getType() + "_APPROVED", order.getCustomerEmail(),
        label + " approved - Inner Nest #" + order.getOrderNumber(),
        customerEmail(label + " approved", "Your request for order #" + order.getOrderNumber() + " was approved.", order,
            List.of("Your " + label.toLowerCase(Locale.ROOT) + " request has been approved. We’ll initiate the refund separately and notify you when it is underway."),
            List.of(new Detail("Order", "#" + order.getOrderNumber()), new Detail("Status", "Approved")),
            "View your orders", frontendUrl + "/#orders", "Refund timing depends on your original payment method and bank."));
  }

  public void refundInitiated(RefundTransaction refund) {
    Order order = refund.getOrder();
    queue("REFUND_PENDING:" + refund.getId(), "REFUND_PENDING", order.getCustomerEmail(),
        "Refund initiated - Inner Nest #" + order.getOrderNumber(),
        customerEmail("Your refund is on its way", "A refund was initiated for order #" + order.getOrderNumber() + ".", order,
            List.of("We initiated your refund to the original payment method."),
            List.of(new Detail("Order", "#" + order.getOrderNumber()), new Detail("Refund amount", money(refund.getAmount())),
                new Detail("Refund reference", refund.getRazorpayRefundId()), new Detail("Status", "Processing")),
            "View your orders", frontendUrl + "/#orders", "Most refunds appear within several working days, depending on your bank."));
  }

  public void refundCompleted(RefundTransaction refund) {
    Order order = refund.getOrder();
    queue("REFUND_PROCESSED:" + refund.getId(), "REFUND_PROCESSED", order.getCustomerEmail(),
        "Refund processed - Inner Nest #" + order.getOrderNumber(),
        customerEmail("Your refund has been processed", "Your refund for order #" + order.getOrderNumber() + " is complete.", order,
            List.of("Your refund has been processed successfully to the original payment method."),
            List.of(new Detail("Order", "#" + order.getOrderNumber()), new Detail("Refund amount", money(refund.getAmount())),
                new Detail("Refund reference", refund.getRefundReference() == null ? refund.getRazorpayRefundId() : refund.getRefundReference()),
                new Detail("Status", "Processed")), "View your orders", frontendUrl + "/#orders",
            "Your bank may take additional time to display the credit in your account."));
  }

  public void refundFailed(RefundTransaction refund) {
    Order order = refund.getOrder();
    queue("REFUND_FAILED:" + refund.getId(), "REFUND_FAILED", order.getCustomerEmail(),
        "Refund update - Inner Nest #" + order.getOrderNumber(),
        customerEmail("An update on your refund", "Our team is reviewing your refund for order #" + order.getOrderNumber() + ".", order,
            List.of("Your refund needs additional attention. Our team has been notified and is working on it."),
            List.of(new Detail("Order", "#" + order.getOrderNumber()), new Detail("Status", "Under review")),
            "View your orders", frontendUrl + "/#orders", "You don’t need to submit another request. We’ll contact you when there is an update."));
    queue("ADMIN_REFUND_FAILED:" + refund.getId(), "ADMIN_REFUND_FAILED", adminEmail,
        "Refund requires attention - #" + order.getOrderNumber(),
        adminEmail("Refund requires attention", "A refund needs manual review.",
            List.of("A refund could not be completed automatically and requires attention."),
            List.of(new Detail("Order", "#" + order.getOrderNumber()), new Detail("Internal refund ID", String.valueOf(refund.getId())),
                new Detail("Amount", money(refund.getAmount())), new Detail("Status", "Action required")),
            "Open admin dashboard", frontendUrl + "/#admin", "No sensitive payment-gateway details are included in this email."));
  }

  private void queue(String key, String type, String recipient, String subject, RenderedEmail body) {
    if (recipient == null || recipient.isBlank() || events.existsByEventKey(key)) return;
    TransactionalEmailEvent saved = events.save(new TransactionalEmailEvent(key, type, recipient, subject, body.plainText(), body.html()));
    publisher.publishEvent(new EmailQueued(saved.getId()));
  }

  private RenderedEmail customerEmail(String title, String preheader, Order order, List<String> paragraphs,
                                      List<Detail> details, String actionLabel, String actionUrl, String note) {
    return template.render(title, preheader, "Hi " + order.getCustomerName() + ",", paragraphs, details, actionLabel, actionUrl, note);
  }

  private RenderedEmail adminEmail(String title, String preheader, List<String> paragraphs, List<Detail> details,
                                   String actionLabel, String actionUrl, String note) {
    return template.render(title, preheader, "Hello Inner Nest team,", paragraphs, details, actionLabel, actionUrl, note);
  }
  private String capitalize(String value) { return value.substring(0, 1).toUpperCase(Locale.ROOT) + value.substring(1); }
  private String money(BigDecimal value) { return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN")).format(value); }
  record EmailQueued(Long id) {}
}
