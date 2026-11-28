-- =============================================================
--  Respaldo completo de la base de datos Dianova (MySQL 8.0)
--  Base: dianova_pf
--  Generar:   mysqldump -u root -p --no-tablespaces --databases dianova_pf > database/respaldo_dianova.sql
--  Restaurar: mysql -u root -p < database/respaldo_dianova.sql
-- =============================================================
-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: dianova_pf
-- ------------------------------------------------------
-- Server version	8.0.46

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `dianova_pf`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `dianova_pf` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `dianova_pf`;

--
-- Table structure for table `etiquetas`
--

DROP TABLE IF EXISTS `etiquetas`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `etiquetas` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `nombre` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  `color` varchar(7) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '#C9A227',
  `creado_en` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_etiquetas_nombre` (`nombre`),
  CONSTRAINT `ck_etiquetas_color` CHECK (regexp_like(`color`,_utf8mb4'^#[0-9A-Fa-f]{6}$'))
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `etiquetas`
--

LOCK TABLES `etiquetas` WRITE;
/*!40000 ALTER TABLE `etiquetas` DISABLE KEYS */;
INSERT INTO `etiquetas` VALUES (1,'Examen','#7B2D3B','2026-11-27 14:56:54'),(2,'Equipo','#8C5A3B','2026-11-27 14:56:54'),(3,'Urgente','#C0392B','2026-11-27 14:56:54'),(4,'Lectura','#C9A227','2026-11-27 14:56:54'),(5,'Proyecto','#6B4226','2026-11-27 14:56:54'),(6,'Practica','#A9714B','2026-11-27 14:56:54'),(7,'Investigacion','#5B3A29','2026-11-27 16:36:39'),(8,'Exposicion','#B5651D','2026-11-27 16:36:39'),(9,'Laboratorio','#4E6E58','2026-11-27 16:36:39'),(10,'Tarea en casa','#9C7C38','2026-11-27 16:36:39');
/*!40000 ALTER TABLE `etiquetas` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `flyway_schema_history`
--

DROP TABLE IF EXISTS `flyway_schema_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `flyway_schema_history` (
  `installed_rank` int NOT NULL,
  `version` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `description` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  `type` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `script` varchar(1000) COLLATE utf8mb4_unicode_ci NOT NULL,
  `checksum` int DEFAULT NULL,
  `installed_by` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `installed_on` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `execution_time` int NOT NULL,
  `success` tinyint(1) NOT NULL,
  PRIMARY KEY (`installed_rank`),
  KEY `flyway_schema_history_s_idx` (`success`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `flyway_schema_history`
--

LOCK TABLES `flyway_schema_history` WRITE;
/*!40000 ALTER TABLE `flyway_schema_history` DISABLE KEYS */;
INSERT INTO `flyway_schema_history` VALUES (1,'1','crear esquema','SQL','V1__crear_esquema.sql',1830576670,'root','2026-11-27 20:56:54',203,1),(2,'2','datos iniciales','SQL','V2__datos_iniciales.sql',-1855859440,'root','2026-11-27 20:56:54',42,1),(3,'3','perfil y notificaciones','SQL','V3__perfil_y_notificaciones.sql',1432363741,'root','2026-11-27 22:36:39',285,1),(4,'4','quitar whatsapp y recordatorios','SQL','V4__quitar_whatsapp_y_recordatorios.sql',-945915362,'root','2026-11-28 00:51:31',113,1),(5,'5','comunicacion registro y recuperacion','SQL','V5__comunicacion_registro_y_recuperacion.sql',-621737441,'root','2026-11-28 01:04:58',156,1),(6,'6','verificacion de correo y telefono','SQL','V6__verificacion_de_correo_y_telefono.sql',-1328439097,'root','2026-11-28 03:44:40',341,1);
/*!40000 ALTER TABLE `flyway_schema_history` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `materias`
--

DROP TABLE IF EXISTS `materias`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `materias` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `nombre` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `profesor` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `color` varchar(7) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '#8C5A3B',
  `usuario_id` bigint NOT NULL,
  `creado_en` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `actualizado_en` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_materias_usuario_nombre` (`usuario_id`,`nombre`),
  CONSTRAINT `fk_materias_usuario` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `ck_materias_color` CHECK (regexp_like(`color`,_utf8mb4'^#[0-9A-Fa-f]{6}$'))
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `materias`
--

LOCK TABLES `materias` WRITE;
/*!40000 ALTER TABLE `materias` DISABLE KEYS */;
INSERT INTO `materias` VALUES (1,'Calculo Diferencial','Laura Mendoza Rivas','#8C5A3B',4,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(2,'Programacion Web','Hector Salgado Nunez','#7B2D3B',4,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(3,'Bases de Datos','Laura Mendoza Rivas','#C9A227',4,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(4,'Ingles V','Laura Mendoza Rivas','#D9B382',4,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(5,'Fisica I','Hector Salgado Nunez','#A9714B',5,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(6,'Programacion Web','Hector Salgado Nunez','#7B2D3B',5,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(7,'Estadistica Aplicada','Hector Salgado Nunez','#6B4226',6,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(8,'Ingles V','Laura Mendoza Rivas','#D9B382',6,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(9,'Quimica General','Laura Mendoza Rivas','#9C6644',7,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(10,'Historia de Mexico','Hector Salgado Nunez','#B08968',8,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(11,'Etica Profesional','Laura Mendoza Rivas','#8A6552',8,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(12,'Redes de Computadoras','Hector Salgado Nunez','#7F5539',9,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(13,'Diseno UX','Laura Mendoza Rivas','#C58940',10,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(14,'Taller de Titulacion','Laura Mendoza Rivas','#6B4226',2,'2026-11-27 14:56:54','2026-11-27 14:56:54');
/*!40000 ALTER TABLE `materias` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `notificaciones`
--

DROP TABLE IF EXISTS `notificaciones`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notificaciones` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `usuario_id` bigint NOT NULL,
  `canal` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `motivo` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `destino` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `asunto` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `estado` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `detalle` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `creado_en` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_notificaciones_usuario_fecha` (`usuario_id`,`creado_en`),
  KEY `idx_notificaciones_fecha` (`creado_en`),
  CONSTRAINT `fk_notificaciones_usuario` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `ck_notificaciones_canal` CHECK ((`canal` in (_utf8mb4'CORREO',_utf8mb4'SMS'))),
  CONSTRAINT `ck_notificaciones_canal_motivo` CHECK ((((`motivo` = _utf8mb4'BIENVENIDA') and (`canal` = _utf8mb4'CORREO')) or ((`motivo` = _utf8mb4'RECUPERACION') and (`canal` = _utf8mb4'SMS')))),
  CONSTRAINT `ck_notificaciones_estado` CHECK ((`estado` in (_utf8mb4'ENVIADO',_utf8mb4'FALLIDO',_utf8mb4'SIMULADO'))),
  CONSTRAINT `ck_notificaciones_motivo` CHECK ((`motivo` in (_utf8mb4'BIENVENIDA',_utf8mb4'RECUPERACION')))
) ENGINE=InnoDB AUTO_INCREMENT=35 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notificaciones`
--

LOCK TABLES `notificaciones` WRITE;
/*!40000 ALTER TABLE `notificaciones` DISABLE KEYS */;
INSERT INTO `notificaciones` VALUES (1,4,'CORREO','BIENVENIDA','ana.torres@alumno.mx','Bienvenida a Dianova','ENVIADO',NULL,'2026-11-20 09:15:00'),(3,5,'CORREO','BIENVENIDA','luis.cruz@alumno.mx','Bienvenida a Dianova','ENVIADO',NULL,'2026-11-20 10:02:00'),(4,6,'CORREO','BIENVENIDA','mariana.lopez@alumno.mx','Bienvenida a Dianova','ENVIADO',NULL,'2026-11-21 08:40:00'),(10,9,'CORREO','BIENVENIDA','carlos.pena@alumno.mx','Bienvenida a Dianova','SIMULADO','Canal deshabilitado en la configuracion','2026-11-25 12:10:00'),(25,5,'SMS','RECUPERACION','+525512340005','Solicitud de recuperacion','ENVIADO',NULL,'2026-11-22 18:05:00'),(28,7,'SMS','RECUPERACION','+525512340007','Solicitud de recuperacion','ENVIADO',NULL,'2026-11-24 19:30:01'),(29,8,'CORREO','BIENVENIDA','sofia.diaz@alumno.mx','Bienvenida a Dianova','ENVIADO',NULL,'2026-11-25 09:00:00'),(30,10,'CORREO','BIENVENIDA','valeria.guzman@alumno.mx','Bienvenida a Dianova','ENVIADO',NULL,'2026-11-25 10:30:00'),(31,7,'CORREO','BIENVENIDA','diego.ramirez@alumno.mx','Bienvenida a Dianova','ENVIADO',NULL,'2026-11-21 11:20:00'),(32,11,'CORREO','BIENVENIDA','jorge.nava@alumno.mx','Bienvenida a Dianova','ENVIADO',NULL,'2026-11-23 16:45:00'),(33,6,'SMS','RECUPERACION','+525512340006','Restablece tu contrasena','ENVIADO',NULL,'2026-11-25 21:10:00'),(34,12,'SMS','RECUPERACION','+525512340012','Restablece tu contrasena','FALLIDO','Twilio respondio 400: el numero no esta verificado en la cuenta de prueba','2026-11-26 13:02:00');
/*!40000 ALTER TABLE `notificaciones` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `roles`
--

DROP TABLE IF EXISTS `roles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `roles` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `nombre` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `descripcion` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `creado_en` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_roles_nombre` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `roles`
--

LOCK TABLES `roles` WRITE;
/*!40000 ALTER TABLE `roles` DISABLE KEYS */;
INSERT INTO `roles` VALUES (1,'ADMIN','Acceso total: gestion de usuarios y CRUD de todos los modulos','2026-11-27 14:56:54'),(2,'DOCENTE','Gestiona sus materias y tareas; consulta el listado de estudiantes','2026-11-27 14:56:54'),(3,'ESTUDIANTE','Gestiona unicamente sus materias, tareas y calendario','2026-11-27 14:56:54');
/*!40000 ALTER TABLE `roles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tarea_etiquetas`
--

DROP TABLE IF EXISTS `tarea_etiquetas`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tarea_etiquetas` (
  `tarea_id` bigint NOT NULL,
  `etiqueta_id` bigint NOT NULL,
  PRIMARY KEY (`tarea_id`,`etiqueta_id`),
  KEY `idx_tarea_etiquetas_etiqueta` (`etiqueta_id`),
  CONSTRAINT `fk_te_etiqueta` FOREIGN KEY (`etiqueta_id`) REFERENCES `etiquetas` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_te_tarea` FOREIGN KEY (`tarea_id`) REFERENCES `tareas` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tarea_etiquetas`
--

LOCK TABLES `tarea_etiquetas` WRITE;
/*!40000 ALTER TABLE `tarea_etiquetas` DISABLE KEYS */;
INSERT INTO `tarea_etiquetas` VALUES (2,1),(17,1),(9,2),(10,2),(12,2),(13,2),(19,2),(20,2),(1,3),(2,3),(5,3),(10,3),(20,3),(4,4),(7,4),(8,4),(12,4),(15,4),(16,4),(17,4),(5,5),(10,5),(13,5),(18,5),(19,5),(20,5),(1,6),(3,6),(4,6),(6,6),(9,6),(11,6),(12,6),(14,6),(18,6);
/*!40000 ALTER TABLE `tarea_etiquetas` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tareas`
--

DROP TABLE IF EXISTS `tareas`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tareas` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `titulo` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `descripcion` varchar(1000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `fecha_entrega` datetime NOT NULL,
  `prioridad` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'MEDIA',
  `completada` tinyint(1) NOT NULL DEFAULT '0',
  `materia_id` bigint DEFAULT NULL,
  `usuario_id` bigint NOT NULL,
  `creado_en` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `actualizado_en` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_tareas_usuario_fecha` (`usuario_id`,`fecha_entrega`),
  KEY `idx_tareas_usuario_estado` (`usuario_id`,`completada`,`fecha_entrega`),
  KEY `idx_tareas_usuario_materia` (`usuario_id`,`materia_id`,`fecha_entrega`),
  KEY `idx_tareas_materia` (`materia_id`),
  KEY `idx_tareas_titulo` (`titulo`),
  CONSTRAINT `fk_tareas_materia` FOREIGN KEY (`materia_id`) REFERENCES `materias` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT `fk_tareas_usuario` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `ck_tareas_prioridad` CHECK ((`prioridad` in (_utf8mb4'BAJA',_utf8mb4'MEDIA',_utf8mb4'ALTA')))
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tareas`
--

LOCK TABLES `tareas` WRITE;
/*!40000 ALTER TABLE `tareas` DISABLE KEYS */;
INSERT INTO `tareas` VALUES (1,'Serie de derivadas 3.2','Resolver los ejercicios 1 al 20 del capitulo 3.','2026-12-02 23:59:00','ALTA',0,1,4,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(2,'Examen parcial de limites','Repasar limites laterales y continuidad.','2026-12-05 09:00:00','ALTA',0,1,4,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(3,'Maquetar landing con Flexbox','Entregar repositorio con HTML y CSS responsivo.','2026-11-30 18:00:00','MEDIA',0,2,4,'2026-11-27 14:56:54','2026-11-27 18:52:23'),(4,'Consumir API con fetch','Practica de peticiones asincronas y manejo de errores.','2026-12-09 18:00:00','MEDIA',0,2,4,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(5,'Modelo entidad-relacion','Diagrama ER normalizado hasta tercera forma normal.','2026-12-04 20:00:00','ALTA',0,3,4,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(6,'Consultas con JOIN','Diez consultas con INNER JOIN y LEFT JOIN.','2026-11-24 20:00:00','BAJA',1,3,4,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(7,'Ensayo: future tenses','Texto de 400 palabras usando will y going to.','2026-12-03 10:00:00','BAJA',0,4,4,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(8,'Leer capitulo 5','Subrayar los conceptos clave antes de la clase.','2026-11-25 08:00:00','BAJA',1,4,4,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(9,'Reporte de laboratorio 4','Mediciones de caida libre y calculo de error.','2026-12-01 13:00:00','MEDIA',0,5,5,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(10,'Proyecto final en equipo','Aplicacion web con autenticacion y roles.','2026-12-12 23:59:00','ALTA',0,6,5,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(11,'Repaso de vectores','Ejercicios impares del capitulo 2.','2026-11-26 19:00:00','BAJA',1,5,5,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(12,'Encuesta y tabla de frecuencias','Aplicar la encuesta a 30 personas y tabular.','2026-12-07 17:00:00','MEDIA',0,7,6,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(13,'Exposicion de unidad 3','Diapositivas y guion de 10 minutos.','2026-12-10 11:00:00','MEDIA',0,8,6,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(14,'Practica de titulacion','Calcular la concentracion de la solucion problema.','2026-11-26 15:00:00','MEDIA',1,9,7,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(15,'Cuestionario de enlaces','Resolver el cuestionario en linea.','2026-12-08 22:00:00','BAJA',0,9,7,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(16,'Linea del tiempo: Revolucion','Diez hechos clave entre 1910 y 1920.','2026-12-08 12:00:00','BAJA',0,10,8,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(17,'Caso practico de etica','Analisis del caso 2 con conclusion personal.','2026-12-10 19:00:00','BAJA',0,11,8,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(18,'Configurar VLANs en simulador','Topologia con tres VLAN y enrutamiento inter-VLAN.','2026-12-06 21:00:00','ALTA',0,12,9,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(19,'Wireframes de la app','Tres pantallas en baja fidelidad con flujo de usuario.','2026-12-11 16:00:00','MEDIA',0,13,10,'2026-11-27 14:56:54','2026-11-27 14:56:54'),(20,'Revisar avances del grupo','Retroalimentacion para los proyectos entregados.','2026-12-09 09:00:00','ALTA',0,14,2,'2026-11-27 14:56:54','2026-11-27 14:56:54');
/*!40000 ALTER TABLE `tareas` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuarios`
--

DROP TABLE IF EXISTS `usuarios`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuarios` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `nombre_completo` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `correo` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `contrasena_hash` varchar(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  `telefono` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `avatar_url` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `rol_id` bigint NOT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  `correo_verificado` tinyint(1) NOT NULL DEFAULT '0',
  `token_verificacion` varchar(36) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `token_version` int NOT NULL DEFAULT '0',
  `reset_token` varchar(36) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `reset_token_expira` datetime DEFAULT NULL,
  `creado_en` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `actualizado_en` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_usuarios_correo` (`correo`),
  UNIQUE KEY `uk_usuarios_telefono` (`telefono`),
  UNIQUE KEY `uk_usuarios_reset_token` (`reset_token`),
  UNIQUE KEY `uk_usuarios_token_verificacion` (`token_verificacion`),
  KEY `idx_usuarios_rol` (`rol_id`),
  KEY `idx_usuarios_nombre` (`nombre_completo`),
  CONSTRAINT `fk_usuarios_rol` FOREIGN KEY (`rol_id`) REFERENCES `roles` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `ck_usuarios_avatar` CHECK (((`avatar_url` is null) or regexp_like(`avatar_url`,_utf8mb4'^https?://'))),
  CONSTRAINT `ck_usuarios_correo` CHECK ((`correo` like _utf8mb4'%_@_%._%')),
  CONSTRAINT `ck_usuarios_telefono` CHECK (((`telefono` is null) or regexp_like(`telefono`,_utf8mb4'^\\+[0-9]{10,15}$')))
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuarios`
--

LOCK TABLES `usuarios` WRITE;
/*!40000 ALTER TABLE `usuarios` DISABLE KEYS */;
INSERT INTO `usuarios` VALUES (1,'Administrador Dianova','admin@dianova.app','$2a$10$9P1WCQ8geC8ZKd2fl1hn/eYkHh3liYb33WqZVNVZNRdlgjhJeIOSC','+525512340001','https://api.dicebear.com/9.x/initials/svg?seed=Admin%20Dianova',1,1,1,NULL,0,NULL,NULL,'2026-11-27 14:56:54','2026-11-27 21:44:40'),(2,'Laura Mendoza Rivas','laura.mendoza@dianova.app','$2a$10$G3vuCtjGEKPmz0bKkdSdIubogAKcjJ1CS226z17.eD42NSJfgrJUG','+525512340002','https://api.dicebear.com/9.x/initials/svg?seed=Laura%20Mendoza',2,1,1,NULL,0,NULL,NULL,'2026-11-27 14:56:54','2026-11-27 21:44:40'),(3,'Hector Salgado Nunez','hector.salgado@dianova.app','$2a$10$G3vuCtjGEKPmz0bKkdSdIubogAKcjJ1CS226z17.eD42NSJfgrJUG','+525512340003',NULL,2,1,1,NULL,0,NULL,NULL,'2026-11-27 14:56:54','2026-11-27 21:44:40'),(4,'Ana Sofia Torres','ana.torres@alumno.mx','$2a$10$NuGcnFRSqNP67uayLh0O7uA74lv84hMzsaqJ31FK7g82NbC0A/Xbq','+525512340004','https://api.dicebear.com/9.x/initials/svg?seed=Ana%20Torres',3,1,1,NULL,0,NULL,NULL,'2026-11-27 14:56:54','2026-11-27 21:44:40'),(5,'Luis Fernando Cruz','luis.cruz@alumno.mx','$2a$10$NuGcnFRSqNP67uayLh0O7uA74lv84hMzsaqJ31FK7g82NbC0A/Xbq','+525512340005',NULL,3,1,1,NULL,0,NULL,NULL,'2026-11-27 14:56:54','2026-11-27 21:44:40'),(6,'Mariana Lopez Vega','mariana.lopez@alumno.mx','$2a$10$NuGcnFRSqNP67uayLh0O7uA74lv84hMzsaqJ31FK7g82NbC0A/Xbq','+525512340006',NULL,3,1,1,NULL,0,NULL,NULL,'2026-11-27 14:56:54','2026-11-27 21:44:40'),(7,'Diego Ramirez Soto','diego.ramirez@alumno.mx','$2a$10$NuGcnFRSqNP67uayLh0O7uA74lv84hMzsaqJ31FK7g82NbC0A/Xbq','+525512340007',NULL,3,1,1,NULL,0,NULL,NULL,'2026-11-27 14:56:54','2026-11-27 21:44:40'),(8,'Sofia Alejandra Diaz','sofia.diaz@alumno.mx','$2a$10$NuGcnFRSqNP67uayLh0O7uA74lv84hMzsaqJ31FK7g82NbC0A/Xbq','+525512340008',NULL,3,1,1,NULL,0,NULL,NULL,'2026-11-27 14:56:54','2026-11-27 21:44:40'),(9,'Carlos Eduardo Pena','carlos.pena@alumno.mx','$2a$10$NuGcnFRSqNP67uayLh0O7uA74lv84hMzsaqJ31FK7g82NbC0A/Xbq','+525512340009',NULL,3,1,1,NULL,0,NULL,NULL,'2026-11-27 14:56:54','2026-11-27 21:44:40'),(10,'Valeria Guzman Ruiz','valeria.guzman@alumno.mx','$2a$10$NuGcnFRSqNP67uayLh0O7uA74lv84hMzsaqJ31FK7g82NbC0A/Xbq','+525512340010',NULL,3,1,1,NULL,0,NULL,NULL,'2026-11-27 14:56:54','2026-11-27 21:44:40'),(11,'Jorge Alberto Nava','jorge.nava@alumno.mx','$2a$10$NuGcnFRSqNP67uayLh0O7uA74lv84hMzsaqJ31FK7g82NbC0A/Xbq','+525512340011',NULL,3,1,1,NULL,0,NULL,NULL,'2026-11-27 14:56:54','2026-11-27 21:44:40'),(12,'Renata Ibarra Solis','renata.ibarra@alumno.mx','$2a$10$NuGcnFRSqNP67uayLh0O7uA74lv84hMzsaqJ31FK7g82NbC0A/Xbq','+525512340012',NULL,3,1,1,NULL,0,NULL,NULL,'2026-11-27 14:56:54','2026-11-27 21:44:40');
/*!40000 ALTER TABLE `usuarios` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed
