-- =============================================================
--  Dianova - V4: alcance final de la comunicacion
--  El equipo decidio no implementar WhatsApp ni los recordatorios
--  de tareas. Quedan dos canales:
--    * CORREO: bienvenida, enlace de recuperacion y aviso de
--              cambio de contrasena.
--    * SMS:    alerta de recuperacion y de cambio de contrasena.
--  V3 ya esta aplicada (y versionada), por eso el ajuste va aqui.
-- =============================================================

-- 1. Quitar del historial los registros de los canales/motivos eliminados.
DELETE FROM notificaciones
 WHERE canal = 'WHATSAPP'
    OR motivo = 'RECORDATORIO';

-- 2. Restringir los catalogos a lo que el sistema realmente envia.
ALTER TABLE notificaciones
    DROP CHECK ck_notificaciones_canal,
    DROP CHECK ck_notificaciones_motivo;

ALTER TABLE notificaciones
    ADD CONSTRAINT ck_notificaciones_canal  CHECK (canal IN ('CORREO','SMS')),
    ADD CONSTRAINT ck_notificaciones_motivo
        CHECK (motivo IN ('BIENVENIDA','RECUPERACION','CONTRASENA_CAMBIADA'));

-- 3. Completar el historial de ejemplo con avisos de los flujos que si existen.
INSERT INTO notificaciones (usuario_id, canal, motivo, destino, asunto, estado, detalle, creado_en) VALUES
  (5,  'SMS',    'RECUPERACION',        '+525512340005',        'Solicitud de recuperacion', 'ENVIADO', NULL, '2026-11-22 18:05:00'),
  (5,  'CORREO', 'RECUPERACION',        'luis.cruz@alumno.mx',  'Restablece tu contrasena',  'ENVIADO', NULL, '2026-11-22 18:05:01'),
  (5,  'SMS',    'CONTRASENA_CAMBIADA', '+525512340005',        'Tu contrasena cambio',      'ENVIADO', NULL, '2026-11-22 18:12:00'),
  (7,  'SMS',    'RECUPERACION',        '+525512340007',        'Solicitud de recuperacion', 'ENVIADO', NULL, '2026-11-24 19:30:01'),
  (8,  'CORREO', 'BIENVENIDA',          'sofia.diaz@alumno.mx', 'Bienvenida a Dianova',      'ENVIADO', NULL, '2026-11-25 09:00:00'),
  (10, 'CORREO', 'BIENVENIDA',          'valeria.guzman@alumno.mx', 'Bienvenida a Dianova',  'ENVIADO', NULL, '2026-11-25 10:30:00');
