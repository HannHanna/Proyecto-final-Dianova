-- =============================================================
--  Dianova - las validaciones de la base de datos deben RECHAZAR
--  todo lo de abajo. Ejecutar con --force para ver los 5 errores:
--    mysql -u root -p --force dianova < database/pruebas_restricciones.sql
-- =============================================================

-- 1. Telefono sin formato internacional -> ck_usuarios_telefono
INSERT INTO usuarios (nombre_completo, correo, contrasena_hash, telefono, rol_id)
VALUES ('Prueba Mala', 'prueba.mala@alumno.mx', 'hash', '5512340000', 3);

-- 2. Correo repetido -> uk_usuarios_correo
INSERT INTO usuarios (nombre_completo, correo, contrasena_hash, rol_id)
VALUES ('Duplicado', 'admin@dianova.app', 'hash', 3);

-- 3. Color que no es hexadecimal -> ck_materias_color
INSERT INTO materias (nombre, profesor, color, usuario_id)
VALUES ('Materia Mala', 'Profesor', 'rojo', 4);

-- 4. Prioridad fuera del catalogo -> ck_tareas_prioridad
INSERT INTO tareas (titulo, fecha_entrega, prioridad, usuario_id)
VALUES ('Tarea Mala', '2026-12-01 10:00:00', 'SUPER', 4);

-- 5. Materia inexistente -> fk_tareas_materia
INSERT INTO tareas (titulo, fecha_entrega, materia_id, usuario_id)
VALUES ('Tarea Huerfana', '2026-12-01 10:00:00', 9999, 4);
