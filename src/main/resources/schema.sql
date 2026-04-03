CREATE TABLE IF NOT EXISTS roles (
    id_rol INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(50) NOT NULL,
    descripcion VARCHAR(255) DEFAULT NULL,
    estado ENUM('ACTIVO', 'INACTIVO') NOT NULL DEFAULT 'ACTIVO',
    PRIMARY KEY (id_rol),
    UNIQUE KEY uk_roles_nombre (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario INT NOT NULL AUTO_INCREMENT,
    id_rol INT NOT NULL,
    tipo_documento VARCHAR(10) NOT NULL,
    numero_documento VARCHAR(20) NOT NULL,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    username VARCHAR(100) NOT NULL,
    telefono VARCHAR(20) DEFAULT NULL,
    foto_url VARCHAR(255) DEFAULT NULL,
    password_hash VARCHAR(255) NOT NULL,
    debe_cambiar_password BOOLEAN NOT NULL DEFAULT FALSE,
    estado ENUM('ACTIVO', 'INACTIVO') NOT NULL DEFAULT 'ACTIVO',
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion DATETIME NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id_usuario),
    UNIQUE KEY uk_usuarios_numero_documento (numero_documento),
    UNIQUE KEY uk_usuarios_email (email),
    UNIQUE KEY uk_usuarios_username (username),
    KEY idx_usuarios_rol (id_rol),
    CONSTRAINT fk_usuarios_rol
        FOREIGN KEY (id_rol) REFERENCES roles (id_rol)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS personal (
    id_visitante INT NOT NULL AUTO_INCREMENT,
    codigo_visitante VARCHAR(20) NOT NULL,
    tipo_documento VARCHAR(10) NOT NULL,
    numero_documento VARCHAR(20) NOT NULL,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    perfil ENUM('APRENDIZ', 'INSTRUCTOR', 'VISITANTE', 'FUNCIONARIO') NOT NULL,
    empresa_dependencia VARCHAR(100) DEFAULT NULL,
    telefono VARCHAR(20) DEFAULT NULL,
    email VARCHAR(100) DEFAULT NULL,
    qr_token VARCHAR(120) DEFAULT NULL,
    estado ENUM('ACTIVO', 'INACTIVO') NOT NULL DEFAULT 'ACTIVO',
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion DATETIME NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id_visitante),
    UNIQUE KEY uk_personal_codigo (codigo_visitante),
    UNIQUE KEY uk_personal_documento (tipo_documento, numero_documento),
    UNIQUE KEY uk_personal_email (email),
    UNIQUE KEY uk_personal_qr_token (qr_token)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS equipos (
    id_equipo INT NOT NULL AUTO_INCREMENT,
    id_visitante INT NOT NULL,
    tipo_equipo VARCHAR(50) NOT NULL,
    marca VARCHAR(50) DEFAULT NULL,
    modelo VARCHAR(50) DEFAULT NULL,
    serial VARCHAR(100) NOT NULL,
    color VARCHAR(30) DEFAULT NULL,
    estado ENUM('ACTIVO', 'INACTIVO') NOT NULL DEFAULT 'ACTIVO',
    observaciones VARCHAR(255) DEFAULT NULL,
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_equipo),
    UNIQUE KEY uk_equipos_serial (serial),
    KEY idx_equipos_visitante (id_visitante),
    CONSTRAINT fk_equipos_visitante
        FOREIGN KEY (id_visitante) REFERENCES personal (id_visitante)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS vehiculos (
    id_vehiculo INT NOT NULL AUTO_INCREMENT,
    id_visitante INT NOT NULL,
    tipo_vehiculo VARCHAR(50) NOT NULL,
    placa VARCHAR(20) NOT NULL,
    marca VARCHAR(50) DEFAULT NULL,
    modelo VARCHAR(50) DEFAULT NULL,
    color VARCHAR(30) DEFAULT NULL,
    estado ENUM('ACTIVO', 'INACTIVO') NOT NULL DEFAULT 'ACTIVO',
    observaciones VARCHAR(255) DEFAULT NULL,
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_vehiculo),
    UNIQUE KEY uk_vehiculos_placa (placa),
    KEY idx_vehiculos_visitante (id_visitante),
    CONSTRAINT fk_vehiculos_visitante
        FOREIGN KEY (id_visitante) REFERENCES personal (id_visitante)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS ingresos (
    id_ingreso BIGINT NOT NULL AUTO_INCREMENT,
    id_visitante INT NOT NULL,
    id_usuario_registra INT NOT NULL,
    tipo_ingreso ENUM('PEATONAL', 'CON_EQUIPO', 'CON_VEHICULO') NOT NULL,
    fecha_hora_ingreso DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_hora_salida DATETIME DEFAULT NULL,
    estado_ingreso ENUM('ACTIVO', 'FINALIZADO') NOT NULL DEFAULT 'ACTIVO',
    id_equipo INT DEFAULT NULL,
    id_vehiculo INT DEFAULT NULL,
    motivo_visita VARCHAR(255) DEFAULT NULL,
    observaciones VARCHAR(255) DEFAULT NULL,
    PRIMARY KEY (id_ingreso),
    KEY idx_ingresos_visitante (id_visitante),
    KEY idx_ingresos_usuario_registra (id_usuario_registra),
    KEY idx_ingresos_equipo (id_equipo),
    KEY idx_ingresos_vehiculo (id_vehiculo),
    KEY idx_ingresos_fecha_hora (fecha_hora_ingreso),
    CONSTRAINT fk_ingresos_visitante
        FOREIGN KEY (id_visitante) REFERENCES personal (id_visitante),
    CONSTRAINT fk_ingresos_usuario_registra
        FOREIGN KEY (id_usuario_registra) REFERENCES usuarios (id_usuario),
    CONSTRAINT fk_ingresos_equipo
        FOREIGN KEY (id_equipo) REFERENCES equipos (id_equipo),
    CONSTRAINT fk_ingresos_vehiculo
        FOREIGN KEY (id_vehiculo) REFERENCES vehiculos (id_vehiculo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


