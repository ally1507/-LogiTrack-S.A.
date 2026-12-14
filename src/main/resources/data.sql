-- =====================================================================
-- LogiTrack S.A. - Datos iniciales
-- INSERT IGNORE: si el registro ya existe (mismo id) no se vuelve a insertar.
-- Contrasena de TODOS los usuarios de prueba: 1234 (guardada con BCrypt)
-- =====================================================================

-- ---------------------- CIUDADES (sedes) ----------------------
INSERT IGNORE INTO ciudad (id, nombre, departamento) VALUES
(1, 'Bucaramanga', 'Santander'),
(2, 'Santa Marta', 'Magdalena'),
(3, 'Bogotá', 'Cundinamarca'),
(4, 'Medellín', 'Antioquia'),
(5, 'Cali', 'Valle del Cauca'),
(6, 'Barranquilla', 'Atlántico');

-- ---------------------- PERSONAS ----------------------
INSERT IGNORE INTO persona (id, documento, nombre, apellido, direccion, correo, telefono, ciudad_id) VALUES
(1,  '1000000001', 'Andrea',   'Salazar',   'Calle 100 # 15-20',        'admin@logitrack.com',      '3001000001', 3),
(2,  '1000000002', 'Marlon',   'Ruiz',      'Carrera 27 # 45-10',       'asesor@logitrack.com',     '3001000002', 1),
(3,  '1000000003', 'Juan',     'Pérez',     'Calle 56 # 30-12',         'jperez@logitrack.com',     '3001000003', 1),
(4,  '1000000004', 'María',    'Gómez',     'Carrera 5 # 22-40',        'mgomez@logitrack.com',     '3001000004', 2),
(5,  '1000000005', 'Luis',     'Rodríguez', 'Avenida 68 # 13-50',       'lrodriguez@logitrack.com', '3001000005', 3),
(6,  '1000000006', 'Camila',   'Rojas',     'Calle 10 # 43-25',         'crojas@logitrack.com',     '3001000006', 4),
(7,  '1000000007', 'Andrés',   'Ortiz',     'Calle 5 # 66-30',          'aortiz@logitrack.com',     '3001000007', 5),
(8,  '1000000008', 'Paola',    'Torres',    'Carrera 54 # 72-18',       'ptorres@logitrack.com',    '3001000008', 6),
(9,  '1000000009', 'David',    'Mora',      'Carrera 34 # 52-08',       'dmora@gmail.com',          '3001000009', 1),
(10, '1000000010', 'Sofía',    'Vargas',    'Calle 9 # 3-15',           'svargas@gmail.com',        '3001000010', 2),
(11, '1000000011', 'Ricardo',  'Castro',    'Carrera 70 # 44-02',       'rcastro@logitrack.com',    '3001000011', 4);

-- ---------------------- USUARIOS ----------------------
-- 1 ADMIN, 1 ASESOR (aprueba / deniega / inactiva), 6 EMPLEADOS activos,
-- 2 solicitudes PENDIENTES y 1 empleado INACTIVO (despedido)
INSERT IGNORE INTO usuario (id, persona_id, username, password, rol, estado, fecha_registro, ultimo_acceso, gestionado_por, fecha_gestion) VALUES
(1,  1,  'admin',      '$2a$10$FpCh00SGXiHrrCJfdlcqoOU2fnkyFZkMnypOmXGnCd4kBcVnViHpO', 'ADMIN',    'ACTIVO',    '2026-01-10 08:00:00', '2026-12-04 18:00:00', NULL, NULL),
(2,  2,  'asesor',     '$2a$10$FpCh00SGXiHrrCJfdlcqoOU2fnkyFZkMnypOmXGnCd4kBcVnViHpO', 'ASESOR',   'ACTIVO',    '2026-01-15 09:00:00', '2026-12-04 17:30:00', 1,    '2026-01-15 10:00:00'),
(3,  3,  'jperez',     '$2a$10$FpCh00SGXiHrrCJfdlcqoOU2fnkyFZkMnypOmXGnCd4kBcVnViHpO', 'EMPLEADO', 'ACTIVO',    '2026-02-01 08:00:00', '2026-12-04 16:00:00', 2,    '2026-02-01 11:00:00'),
(4,  4,  'mgomez',     '$2a$10$FpCh00SGXiHrrCJfdlcqoOU2fnkyFZkMnypOmXGnCd4kBcVnViHpO', 'EMPLEADO', 'ACTIVO',    '2026-02-03 08:00:00', '2026-12-03 15:00:00', 2,    '2026-02-03 11:00:00'),
(5,  5,  'lrodriguez', '$2a$10$FpCh00SGXiHrrCJfdlcqoOU2fnkyFZkMnypOmXGnCd4kBcVnViHpO', 'EMPLEADO', 'ACTIVO',    '2026-02-05 08:00:00', '2026-12-04 12:00:00', 2,    '2026-02-05 11:00:00'),
(6,  6,  'crojas',     '$2a$10$FpCh00SGXiHrrCJfdlcqoOU2fnkyFZkMnypOmXGnCd4kBcVnViHpO', 'EMPLEADO', 'ACTIVO',    '2026-03-01 08:00:00', '2026-12-02 09:00:00', 2,    '2026-03-01 11:00:00'),
(7,  7,  'aortiz',     '$2a$10$FpCh00SGXiHrrCJfdlcqoOU2fnkyFZkMnypOmXGnCd4kBcVnViHpO', 'EMPLEADO', 'ACTIVO',    '2026-03-04 08:00:00', '2026-12-01 17:00:00', 2,    '2026-03-04 11:00:00'),
(8,  8,  'ptorres',    '$2a$10$FpCh00SGXiHrrCJfdlcqoOU2fnkyFZkMnypOmXGnCd4kBcVnViHpO', 'EMPLEADO', 'ACTIVO',    '2026-03-08 08:00:00', '2026-11-30 10:00:00', 2,    '2026-03-08 11:00:00'),
(9,  9,  'dmora',      '$2a$10$FpCh00SGXiHrrCJfdlcqoOU2fnkyFZkMnypOmXGnCd4kBcVnViHpO', 'EMPLEADO', 'PENDIENTE', '2026-12-04 10:00:00', NULL,                  NULL, NULL),
(10, 10, 'svargas',    '$2a$10$FpCh00SGXiHrrCJfdlcqoOU2fnkyFZkMnypOmXGnCd4kBcVnViHpO', 'ASESOR',   'PENDIENTE', '2026-12-04 11:00:00', NULL,                  NULL, NULL),
(11, 11, 'rcastro',    '$2a$10$FpCh00SGXiHrrCJfdlcqoOU2fnkyFZkMnypOmXGnCd4kBcVnViHpO', 'EMPLEADO', 'INACTIVO',  '2026-02-10 08:00:00', '2026-06-20 08:00:00', 2,    '2026-07-01 09:00:00');

-- ---------------------- BODEGAS ----------------------
INSERT IGNORE INTO bodega (id, nombre, ubicacion, capacidad, ciudad_id, encargado_id) VALUES
(1, 'Bodega Central Bucaramanga', 'Zona Industrial Chimitá',     5000, 1, 3),
(2, 'Bodega Norte Bucaramanga',   'Kilómetro 4 vía al mar',      3000, 1, 3),
(3, 'Bodega Puerto Santa Marta',  'Zona Portuaria, Calle 4',     4000, 2, 4),
(4, 'Bodega Principal Bogotá',    'Zona Franca de Fontibón',     8000, 3, 5),
(5, 'Bodega Sur Medellín',        'Autopista Sur # 30-45',       6000, 4, 6),
(6, 'Bodega Acopi Cali',          'Zona Industrial Acopi',       4500, 5, 7),
(7, 'Bodega Vía 40 Barranquilla', 'Vía 40 # 79-120',             5000, 6, 8);

-- ---------------------- CATEGORIAS ----------------------
INSERT IGNORE INTO categoria (id, nombre, descripcion) VALUES
(1, 'Electrodomésticos', 'Línea blanca y pequeños electrodomésticos'),
(2, 'Tecnología',        'Computadores, periféricos y accesorios'),
(3, 'Herramientas',      'Herramientas manuales y eléctricas'),
(4, 'Alimentos',         'Alimentos no perecederos'),
(5, 'Aseo',              'Productos de aseo y limpieza');

-- ---------------------- PRODUCTOS ----------------------
INSERT IGNORE INTO producto (id, nombre, precio, categoria_id) VALUES
(1,  'Nevera 300 litros',          1850000.00, 1),
(2,  'Lavadora 18 kg',             1650000.00, 1),
(3,  'Microondas 20 litros',        420000.00, 1),
(4,  'Portátil 15 pulgadas',       2800000.00, 2),
(5,  'Monitor 24 pulgadas',         720000.00, 2),
(6,  'Teclado inalámbrico',          95000.00, 2),
(7,  'Taladro percutor',            310000.00, 3),
(8,  'Juego de destornilladores',    65000.00, 3),
(9,  'Arroz bulto 25 kg',            98000.00, 4),
(10, 'Aceite 3 litros',              36000.00, 4),
(11, 'Detergente 5 kg',              52000.00, 5),
(12, 'Desinfectante 4 litros',       28000.00, 5);

-- ---------------------- INVENTARIO (stock por bodega) ----------------------
-- Algunos quedan por debajo de 10 para probar el reporte de stock bajo
INSERT IGNORE INTO inventario (id, bodega_id, producto_id, cantidad) VALUES
(1,  1, 1,  40), (2,  1, 2,  25), (3,  1, 4,   8), (4,  1, 9, 200), (5,  1, 11,  6),
(6,  2, 3,  15), (7,  2, 7,  30), (8,  2, 8, 120),
(9,  3, 9, 350), (10, 3, 10, 180), (11, 3, 12,  5),
(12, 4, 4,  60), (13, 4, 5,  45), (14, 4, 6,   9), (15, 4, 1,  20),
(16, 5, 2,  12), (17, 5, 7,   7), (18, 5, 11, 90),
(19, 6, 10, 75), (20, 6, 12, 140), (21, 6, 3,  4),
(22, 7, 1,  18), (23, 7, 9, 260), (24, 7, 6,  55);

-- ---------------------- MOVIMIENTOS (historial) ----------------------
INSERT IGNORE INTO movimiento (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id, observacion) VALUES
(1, '2026-11-10 08:30:00', 'ENTRADA',       3, NULL, 1,    'Compra a proveedor de neveras'),
(2, '2026-11-12 14:00:00', 'SALIDA',        4, 3,    NULL, 'Despacho a cliente mayorista'),
(3, '2026-11-18 10:15:00', 'TRANSFERENCIA', 5, 4,    7,    'Reabastecimiento sede Barranquilla'),
(4, '2026-11-25 09:00:00', 'ENTRADA',       6, NULL, 5,    'Llegada de pedido de herramientas y aseo'),
(5, '2026-12-01 16:40:00', 'SALIDA',        7, 6,    NULL, 'Venta a almacén de cadena'),
(6, '2026-12-03 11:20:00', 'ENTRADA',       5, NULL, 4,    'Importación de equipos de cómputo');

INSERT IGNORE INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad, stock_anterior_origen, stock_nuevo_origen, stock_anterior_destino, stock_nuevo_destino) VALUES
(1, 1, 1,  20, NULL, NULL, 20, 40),
(2, 2, 9,  50, 400,  350,  NULL, NULL),
(3, 3, 6,  55, 64,   9,    0,  55),
(4, 4, 7,   7, NULL, NULL, 0,   7),
(5, 4, 11, 90, NULL, NULL, 0,  90),
(6, 5, 3,   6, 10,   4,    NULL, NULL),
(7, 6, 4,  30, NULL, NULL, 30, 60),
(8, 6, 5,  45, NULL, NULL, 0,  45);
