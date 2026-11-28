-- =============================================================
--  Dianova - V6: registro con verificacion de correo
--    * Al registrarse llega un correo con un enlace; hasta abrirlo
--      la cuenta no puede iniciar sesion (correo_verificado = FALSE).
--    * El telefono pasa a ser obligatorio y unico: la contrasena
--      olvidada se recupera escribiendo el numero y llega por SMS.
-- =============================================================

ALTER TABLE usuarios
    ADD COLUMN correo_verificado  BOOLEAN     NOT NULL DEFAULT FALSE AFTER activo,
    ADD COLUMN token_verificacion VARCHAR(36) NULL                   AFTER correo_verificado,
    ADD UNIQUE KEY uk_usuarios_token_verificacion (token_verificacion);

-- Las cuentas que ya existen (datos de prueba) se dan por verificadas.
UPDATE usuarios SET correo_verificado = TRUE;

ALTER TABLE usuarios
    MODIFY COLUMN telefono VARCHAR(20) NOT NULL,
    ADD UNIQUE KEY uk_usuarios_telefono (telefono);
