ALTER TABLE transactional_email_events
  ADD COLUMN html_body TEXT NULL AFTER body;
