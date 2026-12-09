CREATE DATABASE IF NOT EXISTS FotoLumen CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE FotoLumen;

CREATE TABLE IF NOT EXISTS cliente (
    codigo VARCHAR(10)  NOT NULL PRIMARY KEY,   -- ENT-0001
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS reserva_foto (
    codigo         VARCHAR(10)  NOT NULL PRIMARY KEY,   
    tipo           VARCHAR(10)  NOT NULL,               
    descripcion    VARCHAR(255) NOT NULL,
    sesiones       INT          NOT NULL,
    estado         VARCHAR(20)  NOT NULL,               
    cliente_codigo VARCHAR(10)  NOT NULL,
    personas       INT          NULL,                   
    fondo          VARCHAR(10)  NULL,                   
    escala         VARCHAR(10)  NULL,                   
    edicion        VARCHAR(10)  NULL,                   
    CONSTRAINT fk_reserva_cliente FOREIGN KEY (cliente_codigo) REFERENCES cliente(codigo)
);

INSERT IGNORE INTO cliente (codigo, nombre, correo) VALUES
    ('ENT-0001', 'Ana Pérez', 'ana@correo.cl'),
    ('ENT-0002', 'Luis Soto', 'luis@correo.cl');

INSERT IGNORE INTO reserva_foto
    (codigo, tipo, descripcion, sesiones, estado, cliente_codigo, personas, fondo, escala, edicion) VALUES
    ('FOT-0001', 'RETRATO',  'Retrato familiar',    2, 'Pendiente',  'ENT-0001', 4,    'SIMPLE',   NULL,      NULL),
    ('FOT-0002', 'PRODUCTO', 'Catálogo de joyas',   3, 'En proceso', 'ENT-0002', NULL, NULL,       'PEQUENA', 'AVANZADA'),
    ('FOT-0003', 'RETRATO',  'Sesión corporativa',  1, 'Finalizada', 'ENT-0002', 10,   'ESPECIAL', NULL,      NULL);

USE fotolumen;
SELECT * FROM reserva_foto;
SELECT * FROM cliente;