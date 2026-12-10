CREATE DATABASE IF NOT EXISTS porcinos_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE porcinos_db;

CREATE TABLE IF NOT EXISTS cerdo (
    id INT AUTO_INCREMENT PRIMARY KEY,
    arete VARCHAR(30) NOT NULL UNIQUE,
    raza VARCHAR(80) NOT NULL,
    sexo VARCHAR(10) NOT NULL,
    fecha_nacimiento DATE NULL,
    peso DECIMAL(6, 2) NOT NULL,
    etapa VARCHAR(30) NULL,
    estado BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO cerdo (arete, raza, sexo, fecha_nacimiento, peso, etapa, estado) VALUES
('CR-001', 'Landrace', 'Hembra', '2025-01-15', 185.50, 'Reproductor', TRUE),
('CR-002', 'Duroc', 'Macho', '2025-02-10', 210.00, 'Reproductor', TRUE),
('CR-003', 'Yorkshire', 'Hembra', '2025-06-05', 95.30, 'Ceba', TRUE),
('CR-004', 'Pietrain', 'Macho', '2025-08-20', 60.80, 'Levante', TRUE),
('CR-005', 'Landrace', 'Hembra', '2025-10-01', 25.40, 'Lechón', TRUE),
('CR-006', 'Duroc', 'Macho', '2025-10-01', 27.10, 'Lechón', TRUE),
('CR-007', 'Yorkshire', 'Macho', '2025-05-12', 110.00, 'Ceba', TRUE),
('CR-008', 'Large White', 'Hembra', '2024-11-30', 195.20, 'Reproductor', FALSE),
('CR-009', 'Hampshire', 'Macho', '2025-07-18', 82.60, 'Ceba', TRUE),
('CR-010', 'Criollo', 'Hembra', '2025-09-09', 45.00, 'Levante', TRUE);
