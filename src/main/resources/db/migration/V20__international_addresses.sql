ALTER TABLE saved_addresses
  ADD COLUMN country VARCHAR(2) NOT NULL DEFAULT 'IN' AFTER phone;

ALTER TABLE orders
  ADD COLUMN country VARCHAR(2) NOT NULL DEFAULT 'IN' AFTER customer_email;

ALTER TABLE orders
  MODIFY COLUMN state VARCHAR(120) NULL;

ALTER TABLE orders
  MODIFY COLUMN pincode VARCHAR(20) NULL;

ALTER TABLE razorpay_payment_attempts
  ADD COLUMN country VARCHAR(2) NOT NULL DEFAULT 'IN' AFTER customer_email;

ALTER TABLE razorpay_payment_attempts
  MODIFY COLUMN state VARCHAR(120) NULL;

ALTER TABLE razorpay_payment_attempts
  MODIFY COLUMN pincode VARCHAR(20) NULL;
