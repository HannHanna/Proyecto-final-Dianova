-- =============================================================
--  Dianova - verificacion de la base de datos
--  Uso:  mysql -u root -p dianova < database/verificar.sql
-- =============================================================

SELECT '=== 1. Conteo por tabla (esperado 3/12/14/20/6/35) ===' AS '';
SELECT 'roles' AS tabla, COUNT(*) AS registros FROM roles
UNION ALL SELECT 'usuarios',        COUNT(*) FROM usuarios
UNION ALL SELECT 'materias',        COUNT(*) FROM materias
UNION ALL SELECT 'tareas',          COUNT(*) FROM tareas
UNION ALL SELECT 'etiquetas',       COUNT(*) FROM etiquetas
UNION ALL SELECT 'tarea_etiquetas', COUNT(*) FROM tarea_etiquetas;

SELECT '=== 2. Al menos un usuario por rol ===' AS '';
SELECT r.nombre AS rol, COUNT(u.id) AS usuarios
FROM roles r LEFT JOIN usuarios u ON u.rol_id = r.id
GROUP BY r.id ORDER BY r.id;

SELECT '=== 3. Contrasenas en BCrypt, nunca en texto plano ===' AS '';
SELECT correo, LEFT(contrasena_hash, 7) AS prefijo, LENGTH(contrasena_hash) AS largo
FROM usuarios ORDER BY id LIMIT 3;

SELECT '=== 4. Estructura: 6 tablas, 6 FK, 5 CHECK ===' AS '';
SELECT 'Tablas' AS objeto, COUNT(*) AS total
  FROM information_schema.tables WHERE table_schema = DATABASE()
UNION ALL SELECT 'Llaves foraneas', COUNT(*) FROM information_schema.table_constraints
  WHERE table_schema = DATABASE() AND constraint_type = 'FOREIGN KEY'
UNION ALL SELECT 'Restricciones CHECK', COUNT(*) FROM information_schema.table_constraints
  WHERE table_schema = DATABASE() AND constraint_type = 'CHECK';

SELECT '=== 5. Relacion N:M en funcionamiento (tareas de Ana) ===' AS '';
SELECT t.id, t.titulo, m.nombre AS materia,
       GROUP_CONCAT(e.nombre ORDER BY e.nombre SEPARATOR ', ') AS etiquetas
FROM tareas t
JOIN usuarios u ON u.id = t.usuario_id
LEFT JOIN materias m ON m.id = t.materia_id
LEFT JOIN tarea_etiquetas te ON te.tarea_id = t.id
LEFT JOIN etiquetas e ON e.id = te.etiqueta_id
WHERE u.correo = 'ana.torres@alumno.mx'
GROUP BY t.id ORDER BY t.fecha_entrega;

SELECT '=== 6. Listado paginado (pagina 1, 3 por pagina, pendientes) ===' AS '';
SELECT t.id, t.titulo, t.prioridad, t.fecha_entrega
FROM tareas t
WHERE t.usuario_id = 4 AND t.completada = FALSE
ORDER BY t.fecha_entrega
LIMIT 3 OFFSET 0;

SELECT '=== 7. Plan del listado: debe decir "Using index" y NO "filesort" ===' AS '';
EXPLAIN SELECT t.id FROM tareas t
WHERE t.usuario_id = 4 AND t.materia_id = 2
ORDER BY t.fecha_entrega LIMIT 10;

SELECT '=== 8. Datos que alimentan el calendario ===' AS '';
SELECT DATE(fecha_entrega) AS dia, COUNT(*) AS tareas
FROM tareas WHERE usuario_id = 4
GROUP BY dia ORDER BY dia;

SELECT '=== Verificacion terminada ===' AS '';
