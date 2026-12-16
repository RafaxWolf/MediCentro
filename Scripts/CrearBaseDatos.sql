-- =====================================
--      MediCentro - Base de datos
-- Crea la base medicentro y sus tablas.
-- =====================================

--  ======================
--  1.- SECCION DE BORRADO
--  ======================

DROP DATABASE IF EXISTS medicentro;
CREATE DATABASE medicentro CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE medicentro;

--  =======================
--  2.- SECCION DE CREACION
--  =======================

-- Pacientes
CREATE TABLE paciente (
    id              INT          NOT NULL AUTO_INCREMENT,
    rut             VARCHAR(12)  NOT NULL,
    nombre_completo VARCHAR(120) NOT NULL,
    fono            CHAR(9)      NOT NULL,
    CONSTRAINT pk_paciente PRIMARY KEY (id),
    CONSTRAINT uq_paciente_rut UNIQUE (rut),
    CONSTRAINT ck_paciente_fono CHECK (fono REGEXP '^[0-9]{9}$')
);

-- Fármacos asociados a un paciente.
CREATE TABLE farmaco (
    id                INT          NOT NULL AUTO_INCREMENT,
    tipo              ENUM('Medicamento con receta','Fórmula magistral','Producto dermocosmético') NOT NULL,
    codigo_interno    VARCHAR(12)  NOT NULL,
    nombre_comercial  VARCHAR(100) NOT NULL,
    lab_fabricante    VARCHAR(100) NOT NULL,
    precio_base       INT          NOT NULL,
    stock_disponible  INT          NOT NULL,
    paciente_id       INT          NOT NULL,
    estado            ENUM('Ingresado','En preparación','Listo para retiro','Entregado') NOT NULL DEFAULT 'Ingresado',
    principio_activo  VARCHAR(100) NULL,
    dosis_mg          INT          NULL,
    condicion_venta   ENUM('Receta simple','Receta retenida') NULL,
    forma_farmaceutica ENUM('Crema','Jarabe','Cápsulas') NULL,
    dias_vigencia     INT          NULL,
    tipo_piel         ENUM('Seca','Mixta','Grasa','Sensible') NULL,
    contenido         INT          NULL,
    CONSTRAINT pk_farmaco PRIMARY KEY (id),
    CONSTRAINT uq_farmaco_codigo UNIQUE (codigo_interno),
    CONSTRAINT fk_farmaco_paciente FOREIGN KEY (paciente_id) REFERENCES paciente (id),
    KEY ix_farmaco_paciente_estado (paciente_id, estado),
    KEY ix_farmaco_tipo_estado (tipo, estado),
    CONSTRAINT ck_farmaco_codigo CHECK (codigo_interno REGEXP '^MED-[0-9]{4,8}$'),
    CONSTRAINT ck_farmaco_precio CHECK (precio_base > 0),
    CONSTRAINT ck_farmaco_stock CHECK (stock_disponible >= 0),
    CONSTRAINT ck_farmaco_receta CHECK (
        tipo <> 'Medicamento con receta'
        OR (principio_activo IS NOT NULL AND dosis_mg BETWEEN 1 AND 2000 AND condicion_venta IS NOT NULL)
    ),
    CONSTRAINT ck_farmaco_formula CHECK (
        tipo <> 'Fórmula magistral'
        OR (forma_farmaceutica IS NOT NULL AND dias_vigencia BETWEEN 7 AND 90)
    ),
    CONSTRAINT ck_farmaco_derma CHECK (
        tipo <> 'Producto dermocosmético'
        OR (tipo_piel IS NOT NULL AND contenido BETWEEN 15 AND 1000)
    )
);

COMMIT;

