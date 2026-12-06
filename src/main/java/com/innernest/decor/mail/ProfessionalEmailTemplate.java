package com.innernest.decor.mail;

import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ProfessionalEmailTemplate {
  private static final String BRAND = "Inner Nest Decor";

  public RenderedEmail render(String title, String preheader, String greeting, List<String> paragraphs,
                              List<Detail> details, String actionLabel, String actionUrl, String note) {
    StringBuilder plain = new StringBuilder(greeting).append("\n\n");
    paragraphs.forEach(paragraph -> plain.append(paragraph).append("\n\n"));
    if (!details.isEmpty()) {
      details.forEach(detail -> plain.append(detail.label()).append(": ").append(detail.value()).append('\n'));
      plain.append('\n');
    }
    if (actionLabel != null && actionUrl != null) {
      plain.append(actionLabel).append(": ").append(actionUrl).append("\n\n");
    }
    if (note != null) plain.append(note).append("\n\n");
    plain.append("Warmly,\nThe Inner Nest Decor team");

    StringBuilder detailRows = new StringBuilder();
    for (Detail detail : details) {
      detailRows.append("<tr><td style=\"padding:10px 12px;color:#6b625a;font-size:13px;width:34%;border-bottom:1px solid #eee8e1;vertical-align:top\">")
          .append(escape(detail.label())).append("</td><td style=\"padding:10px 12px;color:#2f2a26;font-size:14px;font-weight:600;border-bottom:1px solid #eee8e1;vertical-align:top\">")
          .append(withBreaks(detail.value())).append("</td></tr>");
    }

    StringBuilder paragraphHtml = new StringBuilder();
    for (String paragraph : paragraphs) {
      paragraphHtml.append("<p style=\"margin:0 0 16px;color:#514a44;font-size:15px;line-height:1.7\">")
          .append(withBreaks(paragraph)).append("</p>");
    }

    String action = actionLabel == null || actionUrl == null ? "" :
        "<table role=\"presentation\" cellspacing=\"0\" cellpadding=\"0\" style=\"margin:26px 0\"><tr><td style=\"border-radius:6px;background:#7b4f3a\"><a href=\""
            + escapeAttribute(actionUrl) + "\" style=\"display:inline-block;padding:13px 22px;color:#ffffff;text-decoration:none;font-size:14px;font-weight:700\">"
            + escape(actionLabel) + "</a></td></tr></table>";
    String detailTable = details.isEmpty() ? "" :
        "<table role=\"presentation\" width=\"100%\" cellspacing=\"0\" cellpadding=\"0\" style=\"margin:22px 0;background:#faf8f5;border:1px solid #eee8e1;border-radius:8px;border-collapse:separate;overflow:hidden\">"
            + detailRows + "</table>";
    String noteHtml = note == null ? "" :
        "<div style=\"margin-top:22px;padding:14px 16px;background:#f6f1ec;border-left:3px solid #b58a6b;color:#655b53;font-size:13px;line-height:1.6\">"
            + withBreaks(note) + "</div>";

    String html = "<!doctype html><html><head><meta charset=\"UTF-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"><title>"
        + escape(title) + "</title></head><body style=\"margin:0;padding:0;background:#f3f0ec;font-family:Arial,Helvetica,sans-serif\">"
        + "<div style=\"display:none;max-height:0;overflow:hidden;opacity:0\">" + escape(preheader) + "</div>"
        + "<table role=\"presentation\" width=\"100%\" cellspacing=\"0\" cellpadding=\"0\" style=\"background:#f3f0ec\"><tr><td align=\"center\" style=\"padding:32px 14px\">"
        + "<table role=\"presentation\" width=\"100%\" cellspacing=\"0\" cellpadding=\"0\" style=\"max-width:620px;background:#ffffff;border-radius:10px;overflow:hidden;box-shadow:0 2px 12px rgba(47,42,38,.08)\">"
        + "<tr><td style=\"padding:24px 32px;background:#2f2a26;color:#ffffff;text-align:center\"><div style=\"font-family:Georgia,serif;font-size:25px;letter-spacing:.8px\">Inner Nest</div><div style=\"margin-top:4px;color:#d9c4b5;font-size:10px;letter-spacing:2.4px;text-transform:uppercase\">Decor</div></td></tr>"
        + "<tr><td style=\"padding:38px 36px 32px\"><h1 style=\"margin:0 0 20px;color:#2f2a26;font-family:Georgia,serif;font-size:27px;font-weight:500;line-height:1.25\">"
        + escape(title) + "</h1><p style=\"margin:0 0 18px;color:#2f2a26;font-size:15px;line-height:1.7\">" + escape(greeting) + "</p>"
        + paragraphHtml + detailTable + action + noteHtml
        + "<p style=\"margin:28px 0 0;color:#514a44;font-size:14px;line-height:1.6\">Warmly,<br><strong>The Inner Nest Decor team</strong></p></td></tr>"
        + "<tr><td style=\"padding:20px 32px;background:#faf8f5;color:#81766d;text-align:center;font-size:11px;line-height:1.6\">This email was sent by " + BRAND + ".<br>Please do not share order or refund references publicly.</td></tr>"
        + "</table></td></tr></table></body></html>";
    return new RenderedEmail(plain.toString(), html);
  }

  private String withBreaks(String value) { return escape(value).replace("\n", "<br>"); }

  private String escape(String value) {
    if (value == null) return "";
    return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
        .replace("\"", "&quot;").replace("'", "&#39;");
  }

  private String escapeAttribute(String value) { return escape(value).replace("`", "&#96;"); }

  public record Detail(String label, String value) {}
  public record RenderedEmail(String plainText, String html) {}
}
