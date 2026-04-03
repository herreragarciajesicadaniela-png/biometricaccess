USE biometric_access;

START TRANSACTION;

INSERT INTO personal (codigo_visitante, tipo_documento, numero_documento, nombres, apellidos, perfil, empresa_dependencia, telefono, email, estado, fecha_registro, fecha_actualizacion)
SELECT 'VIS-DEMO-001', 'CC', '9900000001', 'Laura', 'Mendez', 'APRENDIZ', NULL, '3100000001', 'laura.mendez.demo@correo.com', 'ACTIVO', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM personal WHERE numero_documento = '9900000001');

INSERT INTO personal (codigo_visitante, tipo_documento, numero_documento, nombres, apellidos, perfil, empresa_dependencia, telefono, email, estado, fecha_registro, fecha_actualizacion)
SELECT 'VIS-DEMO-002', 'CC', '9900000002', 'Carlos', 'Rincon', 'INSTRUCTOR', NULL, '3100000002', 'carlos.rincon.demo@correo.com', 'ACTIVO', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM personal WHERE numero_documento = '9900000002');

INSERT INTO personal (codigo_visitante, tipo_documento, numero_documento, nombres, apellidos, perfil, empresa_dependencia, telefono, email, estado, fecha_registro, fecha_actualizacion)
SELECT 'VIS-DEMO-003', 'CC', '9900000003', 'Mariana', 'Lopez', 'FUNCIONARIO', NULL, '3100000003', 'mariana.lopez.demo@correo.com', 'ACTIVO', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM personal WHERE numero_documento = '9900000003');

INSERT INTO personal (codigo_visitante, tipo_documento, numero_documento, nombres, apellidos, perfil, empresa_dependencia, telefono, email, estado, fecha_registro, fecha_actualizacion)
SELECT 'VIS-DEMO-004', 'CC', '9900000004', 'Julian', 'Pardo', 'VISITANTE', 'Empresa Aliada SAS', '3100000004', 'julian.pardo.demo@correo.com', 'ACTIVO', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM personal WHERE numero_documento = '9900000004');

INSERT INTO personal (codigo_visitante, tipo_documento, numero_documento, nombres, apellidos, perfil, empresa_dependencia, telefono, email, estado, fecha_registro, fecha_actualizacion)
SELECT 'VIS-DEMO-005', 'CC', '9900000005', 'Andrea', 'Torres', 'APRENDIZ', NULL, '3100000005', 'andrea.torres.demo@correo.com', 'ACTIVO', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM personal WHERE numero_documento = '9900000005');

INSERT INTO personal (codigo_visitante, tipo_documento, numero_documento, nombres, apellidos, perfil, empresa_dependencia, telefono, email, estado, fecha_registro, fecha_actualizacion)
SELECT 'VIS-DEMO-006', 'CC', '9900000006', 'Sergio', 'Caro', 'FUNCIONARIO', NULL, '3100000006', 'sergio.caro.demo@correo.com', 'ACTIVO', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM personal WHERE numero_documento = '9900000006');

INSERT INTO personal (codigo_visitante, tipo_documento, numero_documento, nombres, apellidos, perfil, empresa_dependencia, telefono, email, estado, fecha_registro, fecha_actualizacion)
SELECT 'VIS-DEMO-007', 'CC', '9900000007', 'Natalia', 'Duarte', 'INSTRUCTOR', NULL, '3100000007', 'natalia.duarte.demo@correo.com', 'ACTIVO', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM personal WHERE numero_documento = '9900000007');

INSERT INTO personal (codigo_visitante, tipo_documento, numero_documento, nombres, apellidos, perfil, empresa_dependencia, telefono, email, estado, fecha_registro, fecha_actualizacion)
SELECT 'VIS-DEMO-008', 'CC', '9900000008', 'Felipe', 'Gomez', 'VISITANTE', 'Tech Solutions', '3100000008', 'felipe.gomez.demo@correo.com', 'ACTIVO', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM personal WHERE numero_documento = '9900000008');

INSERT INTO personal (codigo_visitante, tipo_documento, numero_documento, nombres, apellidos, perfil, empresa_dependencia, telefono, email, estado, fecha_registro, fecha_actualizacion)
SELECT 'VIS-DEMO-009', 'CC', '9900000009', 'Daniela', 'Ruiz', 'APRENDIZ', NULL, '3100000009', 'daniela.ruiz.demo@correo.com', 'ACTIVO', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM personal WHERE numero_documento = '9900000009');

INSERT INTO personal (codigo_visitante, tipo_documento, numero_documento, nombres, apellidos, perfil, empresa_dependencia, telefono, email, estado, fecha_registro, fecha_actualizacion)
SELECT 'VIS-DEMO-010', 'CC', '9900000010', 'Camilo', 'Restrepo', 'FUNCIONARIO', NULL, '3100000010', 'camilo.restrepo.demo@correo.com', 'ACTIVO', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM personal WHERE numero_documento = '9900000010');

INSERT INTO personal (codigo_visitante, tipo_documento, numero_documento, nombres, apellidos, perfil, empresa_dependencia, telefono, email, estado, fecha_registro, fecha_actualizacion)
SELECT 'VIS-DEMO-011', 'CC', '9900000011', 'Paula', 'Rojas', 'INSTRUCTOR', NULL, '3100000011', 'paula.rojas.demo@correo.com', 'ACTIVO', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM personal WHERE numero_documento = '9900000011');

INSERT INTO personal (codigo_visitante, tipo_documento, numero_documento, nombres, apellidos, perfil, empresa_dependencia, telefono, email, estado, fecha_registro, fecha_actualizacion)
SELECT 'VIS-DEMO-012', 'CC', '9900000012', 'Jhon', 'Morales', 'VISITANTE', 'Consultores Andinos', '3100000012', 'jhon.morales.demo@correo.com', 'ACTIVO', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM personal WHERE numero_documento = '9900000012');

INSERT INTO personal (codigo_visitante, tipo_documento, numero_documento, nombres, apellidos, perfil, empresa_dependencia, telefono, email, estado, fecha_registro, fecha_actualizacion)
SELECT 'VIS-DEMO-013', 'CC', '9900000013', 'Tatiana', 'Acosta', 'APRENDIZ', NULL, '3100000013', 'tatiana.acosta.demo@correo.com', 'ACTIVO', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM personal WHERE numero_documento = '9900000013');

INSERT INTO personal (codigo_visitante, tipo_documento, numero_documento, nombres, apellidos, perfil, empresa_dependencia, telefono, email, estado, fecha_registro, fecha_actualizacion)
SELECT 'VIS-DEMO-014', 'CC', '9900000014', 'Esteban', 'Valencia', 'FUNCIONARIO', NULL, '3100000014', 'esteban.valencia.demo@correo.com', 'ACTIVO', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM personal WHERE numero_documento = '9900000014');

INSERT INTO personal (codigo_visitante, tipo_documento, numero_documento, nombres, apellidos, perfil, empresa_dependencia, telefono, email, estado, fecha_registro, fecha_actualizacion)
SELECT 'VIS-DEMO-015', 'CC', '9900000015', 'Lucia', 'Herrera', 'INSTRUCTOR', NULL, '3100000015', 'lucia.herrera.demo@correo.com', 'ACTIVO', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM personal WHERE numero_documento = '9900000015');

INSERT INTO personal (codigo_visitante, tipo_documento, numero_documento, nombres, apellidos, perfil, empresa_dependencia, telefono, email, estado, fecha_registro, fecha_actualizacion)
SELECT 'VIS-DEMO-016', 'CC', '9900000016', 'Miguel', 'Castro', 'VISITANTE', 'Ingenieria Global', '3100000016', 'miguel.castro.demo@correo.com', 'ACTIVO', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM personal WHERE numero_documento = '9900000016');

INSERT INTO personal (codigo_visitante, tipo_documento, numero_documento, nombres, apellidos, perfil, empresa_dependencia, telefono, email, estado, fecha_registro, fecha_actualizacion)
SELECT 'VIS-DEMO-017', 'CC', '9900000017', 'Valentina', 'Navarro', 'APRENDIZ', NULL, '3100000017', 'valentina.navarro.demo@correo.com', 'ACTIVO', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM personal WHERE numero_documento = '9900000017');

INSERT INTO personal (codigo_visitante, tipo_documento, numero_documento, nombres, apellidos, perfil, empresa_dependencia, telefono, email, estado, fecha_registro, fecha_actualizacion)
SELECT 'VIS-DEMO-018', 'CC', '9900000018', 'Oscar', 'Peña', 'FUNCIONARIO', NULL, '3100000018', 'oscar.pena.demo@correo.com', 'ACTIVO', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM personal WHERE numero_documento = '9900000018');

INSERT INTO personal (codigo_visitante, tipo_documento, numero_documento, nombres, apellidos, perfil, empresa_dependencia, telefono, email, estado, fecha_registro, fecha_actualizacion)
SELECT 'VIS-DEMO-019', 'CC', '9900000019', 'Karen', 'Soto', 'VISITANTE', 'Servicios Integrales', '3100000019', 'karen.soto.demo@correo.com', 'ACTIVO', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM personal WHERE numero_documento = '9900000019');

INSERT INTO personal (codigo_visitante, tipo_documento, numero_documento, nombres, apellidos, perfil, empresa_dependencia, telefono, email, estado, fecha_registro, fecha_actualizacion)
SELECT 'VIS-DEMO-020', 'CC', '9900000020', 'Diego', 'Luna', 'INSTRUCTOR', NULL, '3100000020', 'diego.luna.demo@correo.com', 'ACTIVO', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM personal WHERE numero_documento = '9900000020');

-- Personal con 2 equipos
INSERT INTO equipos (id_visitante, tipo_equipo, marca, modelo, serial, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'PORTATIL', 'Lenovo', 'ThinkPad E14', 'EQDEMO0001', 'Negro', 'ACTIVO', 'Equipo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000001' AND NOT EXISTS (SELECT 1 FROM equipos WHERE serial = 'EQDEMO0001');
INSERT INTO equipos (id_visitante, tipo_equipo, marca, modelo, serial, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'CELULAR', 'Samsung', 'A54', 'EQDEMO0002', 'Azul', 'ACTIVO', 'Equipo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000001' AND NOT EXISTS (SELECT 1 FROM equipos WHERE serial = 'EQDEMO0002');

INSERT INTO equipos (id_visitante, tipo_equipo, marca, modelo, serial, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'PORTATIL', 'HP', '245 G9', 'EQDEMO0003', 'Gris', 'ACTIVO', 'Equipo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000002' AND NOT EXISTS (SELECT 1 FROM equipos WHERE serial = 'EQDEMO0003');
INSERT INTO equipos (id_visitante, tipo_equipo, marca, modelo, serial, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'TABLET', 'Samsung', 'Tab S6 Lite', 'EQDEMO0004', 'Rosado', 'ACTIVO', 'Equipo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000002' AND NOT EXISTS (SELECT 1 FROM equipos WHERE serial = 'EQDEMO0004');

INSERT INTO equipos (id_visitante, tipo_equipo, marca, modelo, serial, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'CELULAR', 'Xiaomi', 'Redmi Note 13', 'EQDEMO0005', 'Negro', 'ACTIVO', 'Equipo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000003' AND NOT EXISTS (SELECT 1 FROM equipos WHERE serial = 'EQDEMO0005');
INSERT INTO equipos (id_visitante, tipo_equipo, marca, modelo, serial, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'PORTATIL', 'Dell', 'Inspiron 15', 'EQDEMO0006', 'Plateado', 'ACTIVO', 'Equipo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000003' AND NOT EXISTS (SELECT 1 FROM equipos WHERE serial = 'EQDEMO0006');

INSERT INTO equipos (id_visitante, tipo_equipo, marca, modelo, serial, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'TABLET', 'Huawei', 'MatePad', 'EQDEMO0007', 'Gris', 'ACTIVO', 'Equipo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000004' AND NOT EXISTS (SELECT 1 FROM equipos WHERE serial = 'EQDEMO0007');
INSERT INTO equipos (id_visitante, tipo_equipo, marca, modelo, serial, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'CELULAR', 'Motorola', 'Edge 40', 'EQDEMO0008', 'Verde', 'ACTIVO', 'Equipo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000004' AND NOT EXISTS (SELECT 1 FROM equipos WHERE serial = 'EQDEMO0008');

INSERT INTO equipos (id_visitante, tipo_equipo, marca, modelo, serial, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'PORTATIL', 'Acer', 'Aspire 5', 'EQDEMO0009', 'Negro', 'ACTIVO', 'Equipo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000005' AND NOT EXISTS (SELECT 1 FROM equipos WHERE serial = 'EQDEMO0009');
INSERT INTO equipos (id_visitante, tipo_equipo, marca, modelo, serial, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'OTRO', 'Canon', 'EOS M50', 'EQDEMO0010', 'Negro', 'ACTIVO', 'Camara de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000005' AND NOT EXISTS (SELECT 1 FROM equipos WHERE serial = 'EQDEMO0010');

INSERT INTO equipos (id_visitante, tipo_equipo, marca, modelo, serial, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'CELULAR', 'iPhone', '13', 'EQDEMO0011', 'Blanco', 'ACTIVO', 'Equipo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000006' AND NOT EXISTS (SELECT 1 FROM equipos WHERE serial = 'EQDEMO0011');
INSERT INTO equipos (id_visitante, tipo_equipo, marca, modelo, serial, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'PORTATIL', 'Asus', 'Vivobook 15', 'EQDEMO0012', 'Azul', 'ACTIVO', 'Equipo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000006' AND NOT EXISTS (SELECT 1 FROM equipos WHERE serial = 'EQDEMO0012');

INSERT INTO equipos (id_visitante, tipo_equipo, marca, modelo, serial, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'TABLET', 'Lenovo', 'Tab M10', 'EQDEMO0013', 'Gris', 'ACTIVO', 'Equipo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000007' AND NOT EXISTS (SELECT 1 FROM equipos WHERE serial = 'EQDEMO0013');
INSERT INTO equipos (id_visitante, tipo_equipo, marca, modelo, serial, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'CELULAR', 'Realme', '11 Pro', 'EQDEMO0014', 'Morado', 'ACTIVO', 'Equipo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000007' AND NOT EXISTS (SELECT 1 FROM equipos WHERE serial = 'EQDEMO0014');

-- Personal con 1 equipo y 1 vehiculo
INSERT INTO equipos (id_visitante, tipo_equipo, marca, modelo, serial, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'PORTATIL', 'HP', 'EliteBook', 'EQDEMO0015', 'Negro', 'ACTIVO', 'Equipo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000008' AND NOT EXISTS (SELECT 1 FROM equipos WHERE serial = 'EQDEMO0015');
INSERT INTO vehiculos (id_visitante, tipo_vehiculo, placa, marca, modelo, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'CARRO', 'DEM801', 'Mazda', '2', 'Rojo', 'ACTIVO', 'Vehiculo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000008' AND NOT EXISTS (SELECT 1 FROM vehiculos WHERE placa = 'DEM801');

INSERT INTO equipos (id_visitante, tipo_equipo, marca, modelo, serial, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'CELULAR', 'Samsung', 'S23 FE', 'EQDEMO0016', 'Gris', 'ACTIVO', 'Equipo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000009' AND NOT EXISTS (SELECT 1 FROM equipos WHERE serial = 'EQDEMO0016');
INSERT INTO vehiculos (id_visitante, tipo_vehiculo, placa, marca, modelo, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'MOTO', 'DEM802', 'Yamaha', 'FZ', 'Azul', 'ACTIVO', 'Vehiculo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000009' AND NOT EXISTS (SELECT 1 FROM vehiculos WHERE placa = 'DEM802');

INSERT INTO equipos (id_visitante, tipo_equipo, marca, modelo, serial, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'TABLET', 'Apple', 'iPad Air', 'EQDEMO0017', 'Plateado', 'ACTIVO', 'Equipo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000010' AND NOT EXISTS (SELECT 1 FROM equipos WHERE serial = 'EQDEMO0017');
INSERT INTO vehiculos (id_visitante, tipo_vehiculo, placa, marca, modelo, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'CARRO', 'DEM803', 'Renault', 'Logan', 'Gris', 'ACTIVO', 'Vehiculo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000010' AND NOT EXISTS (SELECT 1 FROM vehiculos WHERE placa = 'DEM803');

INSERT INTO equipos (id_visitante, tipo_equipo, marca, modelo, serial, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'PORTATIL', 'Dell', 'Latitude 3420', 'EQDEMO0018', 'Negro', 'ACTIVO', 'Equipo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000011' AND NOT EXISTS (SELECT 1 FROM equipos WHERE serial = 'EQDEMO0018');
INSERT INTO vehiculos (id_visitante, tipo_vehiculo, placa, marca, modelo, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'BICICLETA', 'SERBICI804', 'Trek', 'Marlin 5', 'Negro', 'ACTIVO', 'Bicicleta de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000011' AND NOT EXISTS (SELECT 1 FROM vehiculos WHERE placa = 'SERBICI804');

INSERT INTO equipos (id_visitante, tipo_equipo, marca, modelo, serial, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'CELULAR', 'Honor', '90', 'EQDEMO0019', 'Verde', 'ACTIVO', 'Equipo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000012' AND NOT EXISTS (SELECT 1 FROM equipos WHERE serial = 'EQDEMO0019');
INSERT INTO vehiculos (id_visitante, tipo_vehiculo, placa, marca, modelo, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'MOTO', 'DEM805', 'Honda', 'CB 125F', 'Rojo', 'ACTIVO', 'Vehiculo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000012' AND NOT EXISTS (SELECT 1 FROM vehiculos WHERE placa = 'DEM805');

INSERT INTO equipos (id_visitante, tipo_equipo, marca, modelo, serial, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'PORTATIL', 'Lenovo', 'IdeaPad 3', 'EQDEMO0020', 'Azul', 'ACTIVO', 'Equipo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000013' AND NOT EXISTS (SELECT 1 FROM equipos WHERE serial = 'EQDEMO0020');
INSERT INTO vehiculos (id_visitante, tipo_vehiculo, placa, marca, modelo, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'CARRO', 'DEM806', 'Chevrolet', 'Onix', 'Blanco', 'ACTIVO', 'Vehiculo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000013' AND NOT EXISTS (SELECT 1 FROM vehiculos WHERE placa = 'DEM806');

INSERT INTO equipos (id_visitante, tipo_equipo, marca, modelo, serial, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'OTRO', 'DJI', 'Osmo Pocket', 'EQDEMO0021', 'Negro', 'ACTIVO', 'Equipo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000014' AND NOT EXISTS (SELECT 1 FROM equipos WHERE serial = 'EQDEMO0021');
INSERT INTO vehiculos (id_visitante, tipo_vehiculo, placa, marca, modelo, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'BICICLETA', 'SERBICI807', 'GW', 'Alligator', 'Naranja', 'ACTIVO', 'Bicicleta de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000014' AND NOT EXISTS (SELECT 1 FROM vehiculos WHERE placa = 'SERBICI807');

-- Personal con 2 vehiculos
INSERT INTO vehiculos (id_visitante, tipo_vehiculo, placa, marca, modelo, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'CARRO', 'DEM901', 'Toyota', 'Corolla', 'Plateado', 'ACTIVO', 'Vehiculo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000015' AND NOT EXISTS (SELECT 1 FROM vehiculos WHERE placa = 'DEM901');
INSERT INTO vehiculos (id_visitante, tipo_vehiculo, placa, marca, modelo, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'MOTO', 'DEM902', 'Suzuki', 'GN 125', 'Negro', 'ACTIVO', 'Vehiculo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000015' AND NOT EXISTS (SELECT 1 FROM vehiculos WHERE placa = 'DEM902');

INSERT INTO vehiculos (id_visitante, tipo_vehiculo, placa, marca, modelo, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'CARRO', 'DEM903', 'Kia', 'Rio', 'Blanco', 'ACTIVO', 'Vehiculo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000016' AND NOT EXISTS (SELECT 1 FROM vehiculos WHERE placa = 'DEM903');
INSERT INTO vehiculos (id_visitante, tipo_vehiculo, placa, marca, modelo, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'BICICLETA', 'SERBICI904', 'Specialized', 'Rockhopper', 'Rojo', 'ACTIVO', 'Bicicleta de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000016' AND NOT EXISTS (SELECT 1 FROM vehiculos WHERE placa = 'SERBICI904');

INSERT INTO vehiculos (id_visitante, tipo_vehiculo, placa, marca, modelo, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'MOTO', 'DEM905', 'Bajaj', 'Pulsar', 'Azul', 'ACTIVO', 'Vehiculo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000017' AND NOT EXISTS (SELECT 1 FROM vehiculos WHERE placa = 'DEM905');
INSERT INTO vehiculos (id_visitante, tipo_vehiculo, placa, marca, modelo, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'BICICLETA', 'SERBICI906', 'Scott', 'Aspect', 'Verde', 'ACTIVO', 'Bicicleta de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000017' AND NOT EXISTS (SELECT 1 FROM vehiculos WHERE placa = 'SERBICI906');

INSERT INTO vehiculos (id_visitante, tipo_vehiculo, placa, marca, modelo, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'CARRO', 'DEM907', 'Hyundai', 'i25', 'Gris', 'ACTIVO', 'Vehiculo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000018' AND NOT EXISTS (SELECT 1 FROM vehiculos WHERE placa = 'DEM907');
INSERT INTO vehiculos (id_visitante, tipo_vehiculo, placa, marca, modelo, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'MOTO', 'DEM908', 'AKT', 'NKD 125', 'Negro', 'ACTIVO', 'Vehiculo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000018' AND NOT EXISTS (SELECT 1 FROM vehiculos WHERE placa = 'DEM908');

INSERT INTO vehiculos (id_visitante, tipo_vehiculo, placa, marca, modelo, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'CARRO', 'DEM909', 'Ford', 'Fiesta', 'Azul', 'ACTIVO', 'Vehiculo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000019' AND NOT EXISTS (SELECT 1 FROM vehiculos WHERE placa = 'DEM909');
INSERT INTO vehiculos (id_visitante, tipo_vehiculo, placa, marca, modelo, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'BICICLETA', 'SERBICI910', 'Venzo', 'Phoenix', 'Negro', 'ACTIVO', 'Bicicleta de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000019' AND NOT EXISTS (SELECT 1 FROM vehiculos WHERE placa = 'SERBICI910');

INSERT INTO vehiculos (id_visitante, tipo_vehiculo, placa, marca, modelo, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'MOTO', 'DEM911', 'TVS', 'Sport', 'Rojo', 'ACTIVO', 'Vehiculo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000020' AND NOT EXISTS (SELECT 1 FROM vehiculos WHERE placa = 'DEM911');
INSERT INTO vehiculos (id_visitante, tipo_vehiculo, placa, marca, modelo, color, estado, observaciones, fecha_registro)
SELECT v.id_visitante, 'CARRO', 'DEM912', 'Nissan', 'Versa', 'Blanco', 'ACTIVO', 'Vehiculo de demostracion', NOW()
FROM personal v WHERE v.numero_documento = '9900000020' AND NOT EXISTS (SELECT 1 FROM vehiculos WHERE placa = 'DEM912');

COMMIT;

