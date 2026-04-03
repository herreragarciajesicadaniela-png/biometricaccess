USE biometric_access;

ALTER TABLE personal
    ADD COLUMN qr_token VARCHAR(120) NULL AFTER email;

UPDATE personal
SET qr_token = CONCAT('PER-', UUID())
WHERE qr_token IS NULL OR TRIM(qr_token) = '';

ALTER TABLE personal
    ADD CONSTRAINT uk_personal_qr_token UNIQUE (qr_token);
