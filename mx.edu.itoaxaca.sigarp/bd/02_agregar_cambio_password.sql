-- =====================================================================
-- SIGARP · Solo si tu base 'sigarp' YA existe (la creaste con el script anterior).
-- Agrega la columna que obliga a cambiar la contraseña temporal.
-- Si vas a crear la base desde cero, usa 01_sigarp_bd.sql (ya la incluye).
-- =====================================================================
USE sigarp;

ALTER TABLE usuario
  ADD COLUMN debe_cambiar_password TINYINT(1) NOT NULL DEFAULT 0
  AFTER activo;

-- Comprobación
SELECT correo, rol, activo, debe_cambiar_password FROM usuario;
