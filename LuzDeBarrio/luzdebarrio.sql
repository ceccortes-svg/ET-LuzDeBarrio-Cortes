CREATE DATABASE IF NOT EXISTS luzdebarrio;

USE luzdebarrio;

CREATE TABLE cliente (
                         codigo VARCHAR(20) NOT NULL,
                         nombre VARCHAR(100) NOT NULL,

                         CONSTRAINT pk_cliente
                             PRIMARY KEY (codigo)
);

CREATE TABLE sesion_fotografica (
                                    codigo VARCHAR(8) NOT NULL,
                                    descripcion VARCHAR(255) NOT NULL,
                                    fecha_registro DATE NOT NULL,
                                    estado VARCHAR(20) NOT NULL,
                                    cliente_codigo VARCHAR(20) NOT NULL,

                                    CONSTRAINT pk_sesion_fotografica
                                        PRIMARY KEY (codigo),

                                    CONSTRAINT fk_sesion_cliente
                                        FOREIGN KEY (cliente_codigo)
                                            REFERENCES cliente(codigo),

                                    CONSTRAINT chk_estado
                                        CHECK (estado IN ('REGISTRADO', 'EN_PROCESO', 'LISTO', 'CERRADO'))
);

CREATE TABLE sesion_retrato (
                                sesion_codigo VARCHAR(8) NOT NULL,
                                persona_participante INT NOT NULL,
                                fotografia_editada INT NOT NULL,

                                CONSTRAINT pk_sesion_retrato
                                    PRIMARY KEY (sesion_codigo),

                                CONSTRAINT fk_retrato_sesion
                                    FOREIGN KEY (sesion_codigo)
                                        REFERENCES sesion_fotografica(codigo)
                                        ON DELETE CASCADE,

                                CONSTRAINT chk_personas
                                    CHECK (persona_participante BETWEEN 1 AND 8),

                                CONSTRAINT chk_fotografias
                                    CHECK (fotografia_editada BETWEEN 1 AND 20)
);

CREATE TABLE sesion_producto (
                                  sesion_codigo VARCHAR(8) NOT NULL,
                                  producto_fotografiado INT NOT NULL,
                                  fondo_utilizado INT NOT NULL,

                                  CONSTRAINT pk_sesion_producto
                                      PRIMARY KEY (sesion_codigo),

                                  CONSTRAINT fk_producto_sesion
                                      FOREIGN KEY (sesion_codigo)
                                          REFERENCES sesion_fotografica(codigo)
                                          ON DELETE CASCADE,

                                  CONSTRAINT chk_producto
                                      CHECK (producto_fotografiado BETWEEN 1 AND 20),

                                  CONSTRAINT chk_fondo
                                      CHECK (fondo_utilizado BETWEEN 1 AND 4)
);