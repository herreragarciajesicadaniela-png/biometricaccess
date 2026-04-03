USE biometric_access;

ALTER TABLE usuarios
    ADD COLUMN debe_cambiar_password BOOLEAN NOT NULL DEFAULT FALSE AFTER password_hash;

UPDATE usuarios
SET debe_cambiar_password = FALSE
WHERE debe_cambiar_password IS NULL;
