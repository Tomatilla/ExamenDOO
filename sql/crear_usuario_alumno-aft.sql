CREATE USER IF NOT EXISTS 'alumno-aft'@'localhost' IDENTIFIED BY 'duoc2026';
GRANT SELECT,INSERT,UPDATE,DELETE ON FotoLumen.* TO 'alumno-aft'@'localhost';