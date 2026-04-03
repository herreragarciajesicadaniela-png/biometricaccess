USE biometric_access;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS auditoria;

RENAME TABLE visitantes TO personal;

SET FOREIGN_KEY_CHECKS = 1;
