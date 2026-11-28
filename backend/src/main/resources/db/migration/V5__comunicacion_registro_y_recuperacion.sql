-- =============================================================
--  Dianova - V5: alcance final de la comunicacion
--  Quedan exactamente dos avisos, cada uno en su canal:
--    * Registro de cuenta     -> CORREO de bienvenida
--    * Contrasena olvidada    -> SMS con el enlace para restablecerla
--  Se retiran el aviso de "contrasena cambiada" y el correo de
--  recuperacion.
-- =============================================================

-- 1. Quitar del historial lo que ya no envia el sistema.
DELETE FROM notificaciones
 WHERE motivo = 'CONTRASENA_CAMBIADA'
    OR (motivo = 'RECUPERACION' AND canal <> 'SMS')
    OR (motivo = 'BIENVENIDA'   AND canal <> 'CORREO');

-- 2. Catalogo de motivos y la regla "cada motivo, su canal".
ALTER TABLE notificaciones
    DROP CHECK ck_notificaciones_motivo;

ALTER TABLE notificaciones
    ADD CONSTRAINT ck_notificaciones_motivo
        CHECK (motivo IN ('BIENVENIDA','RECUPERACION')),
    ADD CONSTRAINT ck_notificaciones_canal_motivo
        CHECK ((motivo = 'BIENVENIDA'   AND canal = 'CORREO')
            OR (motivo = 'RECUPERACION' AND canal = 'SMS'));

-- 3. Historial de ejemplo: vuelve a 12 registros.
INSERT INTO notificaciones (usuario_id, canal, motivo, destino, asunto, estado, detalle, creado_en) VALUES
  (7,  'CORREO', 'BIENVENIDA',   'diego.ramirez@alumno.mx', 'Bienvenida a Dianova',     'ENVIADO', NULL, '2026-11-21 11:20:00'),
  (11, 'CORREO', 'BIENVENIDA',   'jorge.nava@alumno.mx',    'Bienvenida a Dianova',     'ENVIADO', NULL, '2026-11-23 16:45:00'),
  (6,  'SMS',    'RECUPERACION', '+525512340006',           'Restablece tu contrasena', 'ENVIADO', NULL, '2026-11-25 21:10:00'),
  (12, 'SMS',    'RECUPERACION', '+525512340012',           'Restablece tu contrasena', 'FALLIDO',
       'Twilio respondio 400: el numero no esta verificado en la cuenta de prueba', '2026-11-26 13:02:00');
