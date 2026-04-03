USE biometric_access;

ALTER TABLE usuarios
    ADD COLUMN IF NOT EXISTS username VARCHAR(100) NULL AFTER email;

UPDATE usuarios
SET username = LOWER(
    CONCAT(
        REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(SUBSTRING_INDEX(TRIM(nombres), ' ', 1), 'á', 'a'), 'é', 'e'), 'í', 'i'), 'ó', 'o'), 'ú', 'u'), 'ñ', 'n'), 'ü', 'u'), ' ', ''),
        '.',
        REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(SUBSTRING_INDEX(TRIM(apellidos), ' ', 1), 'á', 'a'), 'é', 'e'), 'í', 'i'), 'ó', 'o'), 'ú', 'u'), 'ñ', 'n'), 'ü', 'u'), ' ', '')
    )
)
WHERE username IS NULL OR TRIM(username) = '';

UPDATE usuarios u
JOIN (
    SELECT username
    FROM usuarios
    GROUP BY username
    HAVING COUNT(*) > 1
) repetidos ON repetidos.username = u.username
SET u.username = CONCAT(u.username, u.id_usuario);

ALTER TABLE usuarios
    MODIFY COLUMN username VARCHAR(100) NOT NULL;

ALTER TABLE usuarios
    ADD CONSTRAINT uk_usuarios_username UNIQUE (username);
