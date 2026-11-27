-- =============================================================
--  Dianova - V1: esquema inicial
--  MySQL 8.0 · InnoDB · utf8mb4
--  El esquema lo crea SOLO Flyway. Hibernate corre en modo
--  "validate": comprueba que las entidades calcen, nunca altera.
-- =============================================================

-- -------------------------------------------------------------
-- 1. roles: los tres niveles de acceso del sistema
-- -------------------------------------------------------------
CREATE TABLE roles (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    nombre      VARCHAR(30)  NOT NULL,
    descripcion VARCHAR(150) NOT NULL,
    creado_en   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_roles_nombre (nombre)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- -------------------------------------------------------------
-- 2. usuarios
--    token_version -> el logout lo incrementa y los JWT emitidos
--                     con la version anterior quedan invalidos.
--    reset_token   -> recuperacion de contrasena con caducidad.
-- -------------------------------------------------------------
CREATE TABLE usuarios (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    nombre_completo    VARCHAR(120) NOT NULL,
    correo             VARCHAR(150) NOT NULL,
    contrasena_hash    VARCHAR(60)  NOT NULL,
    telefono           VARCHAR(20)  NULL,
    rol_id             BIGINT       NOT NULL,
    activo             BOOLEAN      NOT NULL DEFAULT TRUE,
    token_version      INT          NOT NULL DEFAULT 0,
    reset_token        VARCHAR(36)  NULL,
    reset_token_expira DATETIME     NULL,
    creado_en          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
                                    ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_usuarios_correo (correo),
    UNIQUE KEY uk_usuarios_reset_token (reset_token),
    KEY idx_usuarios_rol (rol_id),
    KEY idx_usuarios_nombre (nombre_completo),
    CONSTRAINT fk_usuarios_rol FOREIGN KEY (rol_id) REFERENCES roles (id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT ck_usuarios_correo CHECK (correo LIKE '%_@_%._%'),
    CONSTRAINT ck_usuarios_telefono
        CHECK (telefono IS NULL OR telefono REGEXP '^\\+[0-9]{10,15}$')
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- -------------------------------------------------------------
-- 3. materias: cada usuario organiza las suyas
-- -------------------------------------------------------------
CREATE TABLE materias (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    nombre         VARCHAR(100) NOT NULL,
    profesor       VARCHAR(120) NOT NULL,
    color          VARCHAR(7)   NOT NULL DEFAULT '#8C5A3B',
    usuario_id     BIGINT       NOT NULL,
    creado_en      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
                                ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_materias_usuario_nombre (usuario_id, nombre),
    CONSTRAINT fk_materias_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT ck_materias_color CHECK (color REGEXP '^#[0-9A-Fa-f]{6}$')
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- -------------------------------------------------------------
-- 4. tareas: entidad central; alimenta el calendario
--    prioridad es VARCHAR + CHECK (no ENUM) para que JPA valide
--    la columna sin fricciones.
-- -------------------------------------------------------------
CREATE TABLE tareas (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    titulo         VARCHAR(150)  NOT NULL,
    descripcion    VARCHAR(1000) NULL,
    fecha_entrega  DATETIME      NOT NULL,
    prioridad      VARCHAR(10)   NOT NULL DEFAULT 'MEDIA',
    completada     BOOLEAN       NOT NULL DEFAULT FALSE,
    materia_id     BIGINT        NULL,
    usuario_id     BIGINT        NOT NULL,
    creado_en      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP
                                 ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_tareas_usuario_fecha (usuario_id, fecha_entrega),
    KEY idx_tareas_usuario_estado (usuario_id, completada, fecha_entrega),
    KEY idx_tareas_usuario_materia (usuario_id, materia_id, fecha_entrega),
    KEY idx_tareas_materia (materia_id),
    KEY idx_tareas_titulo (titulo),
    CONSTRAINT fk_tareas_materia FOREIGN KEY (materia_id) REFERENCES materias (id)
        ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_tareas_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT ck_tareas_prioridad CHECK (prioridad IN ('BAJA','MEDIA','ALTA'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- -------------------------------------------------------------
-- 5. etiquetas: catalogo simple
-- -------------------------------------------------------------
CREATE TABLE etiquetas (
    id        BIGINT      NOT NULL AUTO_INCREMENT,
    nombre    VARCHAR(40) NOT NULL,
    color     VARCHAR(7)  NOT NULL DEFAULT '#C9A227',
    creado_en DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_etiquetas_nombre (nombre),
    CONSTRAINT ck_etiquetas_color CHECK (color REGEXP '^#[0-9A-Fa-f]{6}$')
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- -------------------------------------------------------------
-- 6. tarea_etiquetas: relacion MUCHOS A MUCHOS
-- -------------------------------------------------------------
CREATE TABLE tarea_etiquetas (
    tarea_id    BIGINT NOT NULL,
    etiqueta_id BIGINT NOT NULL,
    PRIMARY KEY (tarea_id, etiqueta_id),
    KEY idx_tarea_etiquetas_etiqueta (etiqueta_id),
    CONSTRAINT fk_te_tarea FOREIGN KEY (tarea_id) REFERENCES tareas (id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_te_etiqueta FOREIGN KEY (etiqueta_id) REFERENCES etiquetas (id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
