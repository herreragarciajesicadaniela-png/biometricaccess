INSERT INTO roles (nombre, descripcion, estado)
SELECT 'ADMINISTRADOR', 'Acceso total al sistema', 'ACTIVO'
WHERE NOT EXISTS (
    SELECT 1 FROM roles WHERE nombre = 'ADMINISTRADOR'
);

INSERT INTO roles (nombre, descripcion, estado)
SELECT 'COORDINADOR', 'Gestiona usuarios, personal, equipos, vehiculos e ingresos', 'ACTIVO'
WHERE NOT EXISTS (
    SELECT 1 FROM roles WHERE nombre = 'COORDINADOR'
);

INSERT INTO roles (nombre, descripcion, estado)
SELECT 'GUARDA_SEGURIDAD', 'Gestiona ingresos y consultas operativas', 'ACTIVO'
WHERE NOT EXISTS (
    SELECT 1 FROM roles WHERE nombre = 'GUARDA_SEGURIDAD'
);

INSERT INTO usuarios (
    id_rol,
    tipo_documento,
    numero_documento,
    nombres,
    apellidos,
    email,
    username,
    telefono,
    password_hash,
    debe_cambiar_password,
    estado
)
SELECT
    r.id_rol,
    'CC',
    '100000001',
    'Admin',
    'Principal',
    'admin@biometricaccess.com',
    'admin.principal',
    '3000000001',
    '$2y$10$evHOH8Y1AHg9Qpbd1tTM3OrHR8FjKXgnFV4nGBxqVbaWqTKH2GVE.',
    FALSE,
    'ACTIVO'
FROM roles r
WHERE r.nombre = 'ADMINISTRADOR'
  AND NOT EXISTS (
      SELECT 1 FROM usuarios WHERE email = 'admin@biometricaccess.com'
  );
