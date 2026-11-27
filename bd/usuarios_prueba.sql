-- =====================================================================
-- SIGARP · Usuarios de prueba
-- Ejecutar DESPUÉS de 01_sigarp_bd.sql
--
-- Los tres usuarios tienen la contraseña: Sigarp2026
-- Las contraseñas se guardan con PBKDF2
-- (formato de jakarta.security.enterprise Pbkdf2PasswordHash).
-- =====================================================================

-- Si tu cliente no tiene seleccionada la base, quita el comentario
-- de la siguiente línea y pon el nombre de tu base:
-- USE nombre_de_tu_bd;

INSERT INTO usuario (nombre, correo, password_hash, rol, num_control, debe_cambiar_password) VALUES
 ('Oficina de Vinculación', 'admin@sigarp.mx',
  'PBKDF2WithHmacSHA256:2048:/eouQPn2I3Pan9oILAhELt0Ijvq0T9Y7VgAbkaIlhIk=:X0hdFr5/1sCghyTGaLtHBlRG1lGpGW9L4s74GIMkr9Y=', 'ADMIN', NULL, FALSE),
 ('Docente de prueba', 'docente@sigarp.mx',
  'PBKDF2WithHmacSHA256:2048:s6m2mRbAhz7BOVqMj3E03egDKRaal5pArjhZ+FdLn8k=:NBiysThRl6EWi2aXgdvqUf8K6nr+Rbrbip7PbBq3Jz8=', 'DOCENTE', NULL, FALSE),
 ('Estudiante de prueba', 'estudiante@sigarp.mx',
  'PBKDF2WithHmacSHA256:2048:wtbbEUhheZOphhmOP6p6vcIbcUHdZYBnYw9H1j+EtkY=:SJXaNLQNHAS4gc1kT1+II3tEPCIRHi0iAeETIGCKA4Q=', 'ESTUDIANTE', '21160000', FALSE);
