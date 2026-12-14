-- =====================================================================
-- LogiTrack S.A. - Esquema normalizado (3FN)
-- Se ejecuta en cada arranque: CREATE TABLE IF NOT EXISTS no borra datos.
-- =====================================================================

-- Sedes de la empresa
CREATE TABLE IF NOT EXISTS ciudad (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(60) NOT NULL,
    departamento VARCHAR(60) NOT NULL,
    CONSTRAINT uq_ciudad_nombre UNIQUE (nombre)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Datos personales de quien se registra (formulario de registro)
CREATE TABLE IF NOT EXISTS persona (
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    documento VARCHAR(20)  NOT NULL,
    nombre    VARCHAR(60)  NOT NULL,
    apellido  VARCHAR(60)  NOT NULL,
    direccion VARCHAR(120) NOT NULL,
    correo    VARCHAR(120) NOT NULL,
    telefono  VARCHAR(20),
    ciudad_id BIGINT       NOT NULL,
    CONSTRAINT uq_persona_documento UNIQUE (documento),
    CONSTRAINT uq_persona_correo UNIQUE (correo),
    CONSTRAINT fk_persona_ciudad FOREIGN KEY (ciudad_id) REFERENCES ciudad (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Cuenta de acceso de la persona (1 a 1 con persona)
-- rol:    ADMIN | ASESOR | EMPLEADO
-- estado: PENDIENTE | ACTIVO | INACTIVO
CREATE TABLE IF NOT EXISTS usuario (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    persona_id       BIGINT       NOT NULL,
    username         VARCHAR(40)  NOT NULL,
    password         VARCHAR(100) NOT NULL,
    rol              VARCHAR(20)  NOT NULL,
    estado           VARCHAR(20)  NOT NULL,
    fecha_registro   DATETIME     NOT NULL,
    ultimo_acceso    DATETIME,
    gestionado_por   BIGINT,
    fecha_gestion    DATETIME,
    CONSTRAINT uq_usuario_persona UNIQUE (persona_id),
    CONSTRAINT uq_usuario_username UNIQUE (username),
    CONSTRAINT fk_usuario_persona FOREIGN KEY (persona_id) REFERENCES persona (id) ON DELETE CASCADE,
    CONSTRAINT fk_usuario_gestor FOREIGN KEY (gestionado_por) REFERENCES usuario (id) ON DELETE SET NULL,
    CONSTRAINT ck_usuario_rol CHECK (rol IN ('ADMIN', 'ASESOR', 'EMPLEADO')),
    CONSTRAINT ck_usuario_estado CHECK (estado IN ('PENDIENTE', 'ACTIVO', 'INACTIVO'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Bodegas: cada una pertenece a una ciudad y tiene un encargado (EMPLEADO)
CREATE TABLE IF NOT EXISTS bodega (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(80)  NOT NULL,
    ubicacion    VARCHAR(120) NOT NULL,
    capacidad    INT          NOT NULL,
    ciudad_id    BIGINT       NOT NULL,
    encargado_id BIGINT,
    CONSTRAINT uq_bodega_nombre UNIQUE (nombre),
    CONSTRAINT fk_bodega_ciudad FOREIGN KEY (ciudad_id) REFERENCES ciudad (id),
    CONSTRAINT fk_bodega_encargado FOREIGN KEY (encargado_id) REFERENCES usuario (id) ON DELETE SET NULL,
    CONSTRAINT ck_bodega_capacidad CHECK (capacidad > 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS categoria (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(60)  NOT NULL,
    descripcion VARCHAR(200),
    CONSTRAINT uq_categoria_nombre UNIQUE (nombre)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- El stock NO va aqui: depende de la bodega, por eso vive en la tabla inventario
CREATE TABLE IF NOT EXISTS producto (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(80)    NOT NULL,
    precio       DECIMAL(12, 2) NOT NULL,
    categoria_id BIGINT         NOT NULL,
    CONSTRAINT uq_producto_nombre UNIQUE (nombre),
    CONSTRAINT fk_producto_categoria FOREIGN KEY (categoria_id) REFERENCES categoria (id),
    CONSTRAINT ck_producto_precio CHECK (precio > 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Relacion N:M entre bodega y producto con la cantidad disponible
CREATE TABLE IF NOT EXISTS inventario (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    bodega_id   BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    cantidad    INT    NOT NULL DEFAULT 0,
    CONSTRAINT uq_inventario_bodega_producto UNIQUE (bodega_id, producto_id),
    CONSTRAINT fk_inventario_bodega FOREIGN KEY (bodega_id) REFERENCES bodega (id),
    CONSTRAINT fk_inventario_producto FOREIGN KEY (producto_id) REFERENCES producto (id),
    CONSTRAINT ck_inventario_cantidad CHECK (cantidad >= 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Cabecera del movimiento
-- tipo: ENTRADA (solo destino) | SALIDA (solo origen) | TRANSFERENCIA (origen y destino)
CREATE TABLE IF NOT EXISTS movimiento (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    fecha             DATETIME    NOT NULL,
    tipo              VARCHAR(20) NOT NULL,
    usuario_id        BIGINT      NOT NULL,
    bodega_origen_id  BIGINT,
    bodega_destino_id BIGINT,
    observacion       VARCHAR(255),
    CONSTRAINT fk_movimiento_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT fk_movimiento_origen FOREIGN KEY (bodega_origen_id) REFERENCES bodega (id),
    CONSTRAINT fk_movimiento_destino FOREIGN KEY (bodega_destino_id) REFERENCES bodega (id),
    CONSTRAINT ck_movimiento_tipo CHECK (tipo IN ('ENTRADA', 'SALIDA', 'TRANSFERENCIA')),
    INDEX idx_movimiento_fecha (fecha)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Productos y cantidades de cada movimiento, con el stock antes y despues (historial)
CREATE TABLE IF NOT EXISTS detalle_movimiento (
    id                     BIGINT AUTO_INCREMENT PRIMARY KEY,
    movimiento_id          BIGINT NOT NULL,
    producto_id            BIGINT NOT NULL,
    cantidad               INT    NOT NULL,
    stock_anterior_origen  INT,
    stock_nuevo_origen     INT,
    stock_anterior_destino INT,
    stock_nuevo_destino    INT,
    CONSTRAINT fk_detalle_movimiento FOREIGN KEY (movimiento_id) REFERENCES movimiento (id),
    CONSTRAINT fk_detalle_producto FOREIGN KEY (producto_id) REFERENCES producto (id),
    CONSTRAINT ck_detalle_cantidad CHECK (cantidad > 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Auditoria: usuario se guarda como texto para que el registro sobreviva aunque el usuario se elimine.
-- valores_anteriores / valores_nuevos guardan en JSON SOLO los campos que cambiaron.
CREATE TABLE IF NOT EXISTS auditoria (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    operacion          VARCHAR(10) NOT NULL,
    fecha_hora         DATETIME    NOT NULL,
    usuario            VARCHAR(40) NOT NULL,
    entidad            VARCHAR(40) NOT NULL,
    entidad_id         BIGINT,
    valores_anteriores JSON,
    valores_nuevos     JSON,
    CONSTRAINT ck_auditoria_operacion CHECK (operacion IN ('INSERT', 'UPDATE', 'DELETE')),
    INDEX idx_auditoria_usuario (usuario),
    INDEX idx_auditoria_operacion (operacion),
    INDEX idx_auditoria_entidad (entidad),
    INDEX idx_auditoria_fecha (fecha_hora)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
