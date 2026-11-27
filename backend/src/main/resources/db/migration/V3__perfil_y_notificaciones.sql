-- =============================================================
--  Dianova - V3: perfil de usuario y bitacora de notificaciones
--  * usuarios.avatar_url: imagen de perfil para la navbar. NULL
--    significa "usar el avatar por defecto" en el frontend.
--  * notificaciones: registro de cada correo, SMS y WhatsApp que
--    dispara el sistema (registro, recuperacion de contrasena,
--    recordatorios de tareas), con su resultado.
--  * 4 etiquetas mas: el catalogo queda en 10 registros.
-- =============================================================

ALTER TABLE usuarios
    ADD COLUMN avatar_url VARCHAR(255) NULL AFTER telefono,
    ADD CONSTRAINT ck_usuarios_avatar
        CHECK (avatar_url IS NULL OR avatar_url REGEXP '^https?://');

-- -------------------------------------------------------------
-- 7. notificaciones: un renglon por cada envio
--    estado SIMULADO = el canal esta deshabilitado en la configuracion
--    (desarrollo local): el mensaje se arma y se registra, pero no sale.
-- -------------------------------------------------------------
CREATE TABLE notificaciones (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    usuario_id  BIGINT       NOT NULL,
    canal       VARCHAR(10)  NOT NULL,
    motivo      VARCHAR(30)  NOT NULL,
    destino     VARCHAR(150) NOT NULL,
    asunto      VARCHAR(150) NOT NULL,
    estado      VARCHAR(10)  NOT NULL,
    detalle     VARCHAR(500) NULL,
    creado_en   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_notificaciones_usuario_fecha (usuario_id, creado_en),
    KEY idx_notificaciones_fecha (creado_en),
    CONSTRAINT fk_notificaciones_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT ck_notificaciones_canal  CHECK (canal  IN ('CORREO','SMS','WHATSAPP')),
    CONSTRAINT ck_notificaciones_estado CHECK (estado IN ('ENVIADO','FALLIDO','SIMULADO')),
    CONSTRAINT ck_notificaciones_motivo
        CHECK (motivo IN ('BIENVENIDA','RECUPERACION','CONTRASENA_CAMBIADA','RECORDATORIO'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- ---------- etiquetas: el catalogo pasa de 6 a 10 ----------
INSERT INTO etiquetas (id, nombre, color) VALUES
  (7,'Investigacion','#5B3A29'), (8,'Exposicion','#B5651D'),
  (9,'Laboratorio','#4E6E58'),   (10,'Tarea en casa','#9C7C38');

-- ---------- avatares de ejemplo (el resto usa el avatar por defecto) ----------
UPDATE usuarios SET avatar_url = 'https://api.dicebear.com/9.x/initials/svg?seed=Admin%20Dianova'  WHERE id = 1;
UPDATE usuarios SET avatar_url = 'https://api.dicebear.com/9.x/initials/svg?seed=Laura%20Mendoza'  WHERE id = 2;
UPDATE usuarios SET avatar_url = 'https://api.dicebear.com/9.x/initials/svg?seed=Ana%20Torres'     WHERE id = 4;

-- ---------- notificaciones: 12 registros historicos ----------
INSERT INTO notificaciones (usuario_id, canal, motivo, destino, asunto, estado, detalle, creado_en) VALUES
  (4, 'CORREO',   'BIENVENIDA',   'ana.torres@alumno.mx',     'Bienvenida a Dianova',            'ENVIADO',  NULL, '2026-11-20 09:15:00'),
  (4, 'WHATSAPP', 'BIENVENIDA',   '+525512340004',            'Bienvenida a Dianova',            'ENVIADO',  NULL, '2026-11-20 09:15:02'),
  (5, 'CORREO',   'BIENVENIDA',   'luis.cruz@alumno.mx',      'Bienvenida a Dianova',            'ENVIADO',  NULL, '2026-11-20 10:02:00'),
  (6, 'CORREO',   'BIENVENIDA',   'mariana.lopez@alumno.mx',  'Bienvenida a Dianova',            'ENVIADO',  NULL, '2026-11-21 08:40:00'),
  (4, 'WHATSAPP', 'RECORDATORIO', '+525512340004',            'Recordatorio: Problemario de derivadas', 'ENVIADO', NULL, '2026-11-24 08:00:00'),
  (5, 'SMS',      'RECORDATORIO', '+525512340005',            'Recordatorio: Ensayo argumentativo',     'ENVIADO', NULL, '2026-11-24 08:00:05'),
  (7, 'CORREO',   'RECUPERACION', 'diego.ramirez@alumno.mx',  'Restablece tu contrasena',        'ENVIADO',  NULL, '2026-11-24 19:30:00'),
  (7, 'SMS',      'CONTRASENA_CAMBIADA', '+525512340007',     'Tu contrasena cambio',            'ENVIADO',  NULL, '2026-11-24 19:41:00'),
  (8, 'WHATSAPP', 'RECORDATORIO', '+525512340008',            'Recordatorio: Exposicion de unidad 3',   'FALLIDO', 'El numero no ha aceptado el sandbox de WhatsApp', '2026-11-25 08:00:00'),
  (9, 'CORREO',   'BIENVENIDA',   'carlos.pena@alumno.mx',    'Bienvenida a Dianova',            'SIMULADO', 'Canal deshabilitado en la configuracion', '2026-11-25 12:10:00'),
  (2, 'CORREO',   'RECORDATORIO', 'laura.mendoza@dianova.app','Recordatorio: Revisar avances del grupo','ENVIADO', NULL, '2026-11-26 07:30:00'),
  (10,'SMS',      'RECORDATORIO', '+525512340010',            'Recordatorio: Wireframes de la app',     'ENVIADO', NULL, '2026-11-26 08:00:00');
