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
                                personas_participantes INT NOT NULL,
                                fotografias_editadas INT NOT NULL,

                                CONSTRAINT pk_sesion_retrato
                                    PRIMARY KEY (sesion_codigo),

                                CONSTRAINT fk_retrato_sesion
                                    FOREIGN KEY (sesion_codigo)
                                        REFERENCES sesion_fotografica(codigo)
                                        ON DELETE CASCADE,

                                CONSTRAINT chk_personas
                                    CHECK (personas_participantes BETWEEN 1 AND 8),

                                CONSTRAINT chk_fotografias
                                    CHECK (fotografias_editadas BETWEEN 1 AND 20)
);

CREATE TABLE sesion_productos (
                                  sesion_codigo VARCHAR(8) NOT NULL,
                                  productos_fotografiados INT NOT NULL,
                                  fondos_utilizados INT NOT NULL,

                                  CONSTRAINT pk_sesion_productos
                                      PRIMARY KEY (sesion_codigo),

                                  CONSTRAINT fk_productos_sesion
                                      FOREIGN KEY (sesion_codigo)
                                          REFERENCES sesion_fotografica(codigo)
                                          ON DELETE CASCADE,

                                  CONSTRAINT chk_productos
                                      CHECK (productos_fotografiados BETWEEN 1 AND 20),

                                  CONSTRAINT chk_fondos
                                      CHECK (fondos_utilizados BETWEEN 1 AND 4)
);