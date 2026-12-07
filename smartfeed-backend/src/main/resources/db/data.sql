-- =============================================================================
-- DATOS SEMILLA (SMARTFEED MARINE) - Script Idempotente
-- =============================================================================

-- 1. USUARIOS DE PRUEBA (Oficina, Barco y Buceo)
INSERT IGNORE INTO USUARIO (email, password_hash, nombre_completo, rol, activo)
VALUES
('sergio.tecnico@smartfeed.es', '$2a$10$demoHashTecnico123456789012345678901234567890', 'Sergio Crespo (Técnico)', 'TECNICO_OFICINA', TRUE),
('ruben.marinero@smartfeed.es', '$2a$10$demoHashMarinero12345678901234567890123456789', 'Rubén Gallego (Marinero)', 'MARINERO', TRUE),
('carlos.buzo@smartfeed.es', '$2a$10$demoHashBuzo123456789012345678901234567890123', 'Carlos Ruiz (Buzo)', 'BUZO', TRUE);

-- 2. ESPECIES MARINAS
INSERT IGNORE INTO ESPECIE (nombre_comun, nombre_cientifico, fcr_referencia_medio, temp_min_operativa, temp_max_operativa)
VALUES
('Dorada', 'Sparus aurata', 1.40, 12.00, 28.00),
('Lubina', 'Dicentrarchus labrax', 1.60, 11.00, 27.00);

-- 3. JAULAS MARINAS (2 activas y 1 vacía para probar traslados)
INSERT IGNORE INTO JAULA (codigo_jaula, diametro_m, estado_operativo)
VALUES
('J-01', 25.00, 'ACTIVA'),
('J-02', 25.00, 'VACIA'),
('J-03', 30.00, 'ACTIVA');

-- 4. LOTES DE PECES EN ENGORDE (Protegido frente al trigger tg_check_jaula_ocupada_insert)
INSERT INTO LOTE_PECES (
    codigo_lote,
    id_especie,
    id_jaula_actual,
    fecha_siembra,
    cantidad_inicial,
    cantidad_actual,
    peso_medio_inicial_g,
    peso_medio_actual_g,
    fecha_ultimo_muestreo,
    biomasa_actual_kg,
    estado_lote
)
SELECT
    'LOTE-DOR-2026-A', 1, 1, '2026-04-15', 42000, 40000, 25.00, 180.00, '2026-11-25', 7200.00, 'EN_ENGORDE'
    WHERE NOT EXISTS (
    SELECT 1
    FROM LOTE_PECES
    WHERE codigo_lote = 'LOTE-DOR-2026-A'
       OR (id_jaula_actual = 1 AND estado_lote = 'EN_ENGORDE')
);

INSERT INTO LOTE_PECES (
    codigo_lote,
    id_especie,
    id_jaula_actual,
    fecha_siembra,
    cantidad_inicial,
    cantidad_actual,
    peso_medio_inicial_g,
    peso_medio_actual_g,
    fecha_ultimo_muestreo,
    biomasa_actual_kg,
    estado_lote
)
SELECT
    'LOTE-LUB-2026-B', 2, 3, '2026-07-01', 51000, 50000, 18.00, 75.00, '2026-11-25', 3750.00, 'EN_ENGORDE'
    WHERE NOT EXISTS (
    SELECT 1
    FROM LOTE_PECES
    WHERE codigo_lote = 'LOTE-LUB-2026-B'
       OR (id_jaula_actual = 3 AND estado_lote = 'EN_ENGORDE')
);

-- 5. CATÁLOGO DE PIENSOS (Sin UNIQUE en schema.sql, protegido con WHERE NOT EXISTS)
INSERT INTO PIENSO (
    nombre_comercial,
    fabricante,
    tamano_pellet_mm,
    peso_pez_min_g,
    peso_pez_max_g,
    peso_saco_kg,
    es_medicado,
    medicamento_activo
)
SELECT
    'Efico Marine 4.5', 'BioMar', 4.5, 100.00, 350.00, 25.0, FALSE, NULL
    WHERE NOT EXISTS (
    SELECT 1
    FROM PIENSO
    WHERE nombre_comercial = 'Efico Marine 4.5'
);

INSERT INTO PIENSO (
    nombre_comercial,
    fabricante,
    tamano_pellet_mm,
    peso_pez_min_g,
    peso_pez_max_g,
    peso_saco_kg,
    es_medicado,
    medicamento_activo
)
SELECT
    'Skretting Optibass 3.0', 'Skretting', 3.0, 40.00, 120.00, 25.0, FALSE, NULL
    WHERE NOT EXISTS (
    SELECT 1
    FROM PIENSO
    WHERE nombre_comercial = 'Skretting Optibass 3.0'
);

-- 6. LOTES DE PIENSO EN ALMACÉN (Con fechas escalonadas para rotación FEFO)
INSERT IGNORE INTO LOTE_PIENSO (
    codigo_lote_fabrica,
    id_pienso,
    fecha_fabricacion,
    fecha_recepcion,
    fecha_caducidad,
    sacos_recibidos,
    sacos_disponibles,
    estado_lote
)
VALUES
('LOT-BM-2026-01', 1, '2026-08-15', '2026-09-01', '2027-02-15', 20.00, 15.00, 'ACTIVO'),
('LOT-BM-2026-02', 1, '2026-10-10', '2026-10-20', '2027-06-30', 40.00, 40.00, 'ACTIVO'),
('LOT-SK-2026-01', 2, '2026-09-05', '2026-09-18', '2027-03-20', 30.00, 30.00, 'ACTIVO');

-- 7. LECTURA DE TEMPERATURA DE REFERENCIA
INSERT IGNORE INTO REGISTRO_TEMPERATURA (
    fecha,
    temperatura_c,
    fecha_hora_registro,
    id_usuario
)
VALUES
('2026-12-06', 19.50, '2026-12-06 08:00:00', 1);