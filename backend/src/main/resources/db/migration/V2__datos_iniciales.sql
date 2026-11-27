-- =============================================================
--  Dianova - V2: catalogos y datos de prueba
--  Contrasenas con BCrypt (coste 10). En texto plano solo en el
--  README, para la evaluacion:
--    admin@dianova.app        -> Dianova#2026
--    *@dianova.app (docentes) -> Docente#2026
--    *@alumno.mx  (alumnos)   -> Alumno#2026
-- =============================================================

-- ---------- roles: los 3 niveles de acceso ----------
INSERT INTO roles (id, nombre, descripcion) VALUES
  (1, 'ADMIN',      'Acceso total: gestion de usuarios y CRUD de todos los modulos'),
  (2, 'DOCENTE',    'Gestiona sus materias y tareas; consulta el listado de estudiantes'),
  (3, 'ESTUDIANTE', 'Gestiona unicamente sus materias, tareas y calendario');

-- ---------- usuarios: 12 registros, al menos 1 por rol ----------
INSERT INTO usuarios (id, nombre_completo, correo, contrasena_hash, telefono, rol_id) VALUES
  (1,  'Administrador Dianova','admin@dianova.app',         '$2a$10$9P1WCQ8geC8ZKd2fl1hn/eYkHh3liYb33WqZVNVZNRdlgjhJeIOSC','+525512340001',1),
  (2,  'Laura Mendoza Rivas', 'laura.mendoza@dianova.app',  '$2a$10$G3vuCtjGEKPmz0bKkdSdIubogAKcjJ1CS226z17.eD42NSJfgrJUG','+525512340002',2),
  (3,  'Hector Salgado Nunez','hector.salgado@dianova.app', '$2a$10$G3vuCtjGEKPmz0bKkdSdIubogAKcjJ1CS226z17.eD42NSJfgrJUG','+525512340003',2),
  (4,  'Ana Sofia Torres',    'ana.torres@alumno.mx',       '$2a$10$NuGcnFRSqNP67uayLh0O7uA74lv84hMzsaqJ31FK7g82NbC0A/Xbq','+525512340004',3),
  (5,  'Luis Fernando Cruz',  'luis.cruz@alumno.mx',        '$2a$10$NuGcnFRSqNP67uayLh0O7uA74lv84hMzsaqJ31FK7g82NbC0A/Xbq','+525512340005',3),
  (6,  'Mariana Lopez Vega',  'mariana.lopez@alumno.mx',    '$2a$10$NuGcnFRSqNP67uayLh0O7uA74lv84hMzsaqJ31FK7g82NbC0A/Xbq','+525512340006',3),
  (7,  'Diego Ramirez Soto',  'diego.ramirez@alumno.mx',    '$2a$10$NuGcnFRSqNP67uayLh0O7uA74lv84hMzsaqJ31FK7g82NbC0A/Xbq','+525512340007',3),
  (8,  'Sofia Alejandra Diaz','sofia.diaz@alumno.mx',       '$2a$10$NuGcnFRSqNP67uayLh0O7uA74lv84hMzsaqJ31FK7g82NbC0A/Xbq','+525512340008',3),
  (9,  'Carlos Eduardo Pena', 'carlos.pena@alumno.mx',      '$2a$10$NuGcnFRSqNP67uayLh0O7uA74lv84hMzsaqJ31FK7g82NbC0A/Xbq','+525512340009',3),
  (10, 'Valeria Guzman Ruiz', 'valeria.guzman@alumno.mx',   '$2a$10$NuGcnFRSqNP67uayLh0O7uA74lv84hMzsaqJ31FK7g82NbC0A/Xbq','+525512340010',3),
  (11, 'Jorge Alberto Nava',  'jorge.nava@alumno.mx',       '$2a$10$NuGcnFRSqNP67uayLh0O7uA74lv84hMzsaqJ31FK7g82NbC0A/Xbq','+525512340011',3),
  (12, 'Renata Ibarra Solis', 'renata.ibarra@alumno.mx',    '$2a$10$NuGcnFRSqNP67uayLh0O7uA74lv84hMzsaqJ31FK7g82NbC0A/Xbq','+525512340012',3);

-- ---------- etiquetas ----------
INSERT INTO etiquetas (id, nombre, color) VALUES
  (1,'Examen','#7B2D3B'), (2,'Equipo','#8C5A3B'), (3,'Urgente','#C0392B'),
  (4,'Lectura','#C9A227'), (5,'Proyecto','#6B4226'), (6,'Practica','#A9714B');

-- ---------- materias: 14 registros ----------
INSERT INTO materias (id, nombre, profesor, color, usuario_id) VALUES
  (1, 'Calculo Diferencial',   'Laura Mendoza Rivas',  '#8C5A3B', 4),
  (2, 'Programacion Web',      'Hector Salgado Nunez', '#7B2D3B', 4),
  (3, 'Bases de Datos',        'Laura Mendoza Rivas',  '#C9A227', 4),
  (4, 'Ingles V',              'Laura Mendoza Rivas',  '#D9B382', 4),
  (5, 'Fisica I',              'Hector Salgado Nunez', '#A9714B', 5),
  (6, 'Programacion Web',      'Hector Salgado Nunez', '#7B2D3B', 5),
  (7, 'Estadistica Aplicada',  'Hector Salgado Nunez', '#6B4226', 6),
  (8, 'Ingles V',              'Laura Mendoza Rivas',  '#D9B382', 6),
  (9, 'Quimica General',       'Laura Mendoza Rivas',  '#9C6644', 7),
  (10,'Historia de Mexico',    'Hector Salgado Nunez', '#B08968', 8),
  (11,'Etica Profesional',     'Laura Mendoza Rivas',  '#8A6552', 8),
  (12,'Redes de Computadoras', 'Hector Salgado Nunez', '#7F5539', 9),
  (13,'Diseno UX',             'Laura Mendoza Rivas',  '#C58940', 10),
  (14,'Taller de Titulacion',  'Laura Mendoza Rivas',  '#6B4226', 2);

-- ---------- tareas: 20 registros ----------
INSERT INTO tareas (id, titulo, descripcion, fecha_entrega, prioridad, completada, materia_id, usuario_id) VALUES
  (1, 'Serie de derivadas 3.2',        'Resolver los ejercicios 1 al 20 del capitulo 3.',        '2026-12-02 23:59:00','ALTA', FALSE,1, 4),
  (2, 'Examen parcial de limites',     'Repasar limites laterales y continuidad.',               '2026-12-05 09:00:00','ALTA', FALSE,1, 4),
  (3, 'Maquetar landing con Flexbox',  'Entregar repositorio con HTML y CSS responsivo.',        '2026-11-30 18:00:00','MEDIA',FALSE,2, 4),
  (4, 'Consumir API con fetch',        'Practica de peticiones asincronas y manejo de errores.', '2026-12-09 18:00:00','MEDIA',FALSE,2, 4),
  (5, 'Modelo entidad-relacion',       'Diagrama ER normalizado hasta tercera forma normal.',    '2026-12-04 20:00:00','ALTA', FALSE,3, 4),
  (6, 'Consultas con JOIN',            'Diez consultas con INNER JOIN y LEFT JOIN.',             '2026-11-24 20:00:00','BAJA', TRUE, 3, 4),
  (7, 'Ensayo: future tenses',         'Texto de 400 palabras usando will y going to.',          '2026-12-03 10:00:00','BAJA', FALSE,4, 4),
  (8, 'Leer capitulo 5',               'Subrayar los conceptos clave antes de la clase.',        '2026-11-25 08:00:00','BAJA', TRUE, 4, 4),
  (9, 'Reporte de laboratorio 4',      'Mediciones de caida libre y calculo de error.',          '2026-12-01 13:00:00','MEDIA',FALSE,5, 5),
  (10,'Proyecto final en equipo',      'Aplicacion web con autenticacion y roles.',              '2026-12-12 23:59:00','ALTA', FALSE,6, 5),
  (11,'Repaso de vectores',            'Ejercicios impares del capitulo 2.',                     '2026-11-26 19:00:00','BAJA', TRUE, 5, 5),
  (12,'Encuesta y tabla de frecuencias','Aplicar la encuesta a 30 personas y tabular.',          '2026-12-07 17:00:00','MEDIA',FALSE,7, 6),
  (13,'Exposicion de unidad 3',        'Diapositivas y guion de 10 minutos.',                    '2026-12-10 11:00:00','MEDIA',FALSE,8, 6),
  (14,'Practica de titulacion',        'Calcular la concentracion de la solucion problema.',     '2026-11-26 15:00:00','MEDIA',TRUE, 9, 7),
  (15,'Cuestionario de enlaces',       'Resolver el cuestionario en linea.',                     '2026-12-08 22:00:00','BAJA', FALSE,9, 7),
  (16,'Linea del tiempo: Revolucion',  'Diez hechos clave entre 1910 y 1920.',                   '2026-12-08 12:00:00','BAJA', FALSE,10,8),
  (17,'Caso practico de etica',        'Analisis del caso 2 con conclusion personal.',           '2026-12-10 19:00:00','BAJA', FALSE,11,8),
  (18,'Configurar VLANs en simulador', 'Topologia con tres VLAN y enrutamiento inter-VLAN.',     '2026-12-06 21:00:00','ALTA', FALSE,12,9),
  (19,'Wireframes de la app',          'Tres pantallas en baja fidelidad con flujo de usuario.', '2026-12-11 16:00:00','MEDIA',FALSE,13,10),
  (20,'Revisar avances del grupo',     'Retroalimentacion para los proyectos entregados.',       '2026-12-09 09:00:00','ALTA', FALSE,14,2);

-- ---------- tarea_etiquetas: relacion N:M, 35 vinculos ----------
INSERT INTO tarea_etiquetas (tarea_id, etiqueta_id) VALUES
  (1,3),(1,6), (2,1),(2,3), (3,6), (4,6),(4,4), (5,5),(5,3), (6,6),
  (7,4), (8,4), (9,6),(9,2), (10,5),(10,2),(10,3), (11,6), (12,2),(12,6),
  (13,2),(13,5), (14,6), (15,4), (16,4), (17,4),(17,1), (18,5),(18,6),
  (19,5),(19,2), (20,5),(20,2),(20,3), (12,4);
