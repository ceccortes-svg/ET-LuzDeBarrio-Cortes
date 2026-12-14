package cl.duoc.luzdebarrio.dao;

import cl.duoc.luzdebarrio.config.ConexionBD;
import cl.duoc.luzdebarrio.model.Cliente;
import cl.duoc.luzdebarrio.model.EstadoSesion;
import cl.duoc.luzdebarrio.model.SesionFotografica;
import cl.duoc.luzdebarrio.model.SesionProductos;
import cl.duoc.luzdebarrio.model.SesionRetrato;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SesionFotograficaJdbcDAO implements SesionFotograficaDAO {

    @Override
    public List<SesionFotografica> obtenerTodas() {
        String sql = """
                SELECT
                    sf.codigo,
                    sf.descripcion,
                    sf.fecha_registro,
                    sf.estado,
                    c.codigo AS cliente_codigo,
                    c.nombre AS cliente_nombre,
                    sr.sesion_codigo AS retrato_codigo,
                    sr.personas_participantes,
                    sr.fotografias_editadas,
                    sp.sesion_codigo AS productos_codigo,
                    sp.productos_fotografiados,
                    sp.fondos_utilizados
                FROM sesion_fotografica sf
                INNER JOIN cliente c
                    ON sf.cliente_codigo = c.codigo
                LEFT JOIN sesion_retrato sr
                    ON sf.codigo = sr.sesion_codigo
                LEFT JOIN sesion_productos sp
                    ON sf.codigo = sp.sesion_codigo
                ORDER BY sf.codigo
                """;

        List<SesionFotografica> sesiones = new ArrayList<>();

        try (
                Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                ResultSet resultado = sentencia.executeQuery()
        ) {
            while (resultado.next()) {
                sesiones.add(construirSesion(resultado));
            }

            return sesiones;

        } catch (SQLException ex) {
            throw new PersistenciaException(
                    "No fue posible obtener las sesiones fotográficas.",
                    ex
            );
        }
    }

    @Override
    public SesionFotografica buscarPorCodigo(String codigo) {
        String sql = """
                SELECT
                    sf.codigo,
                    sf.descripcion,
                    sf.fecha_registro,
                    sf.estado,
                    c.codigo AS cliente_codigo,
                    c.nombre AS cliente_nombre,
                    sr.sesion_codigo AS retrato_codigo,
                    sr.personas_participantes,
                    sr.fotografias_editadas,
                    sp.sesion_codigo AS productos_codigo,
                    sp.productos_fotografiados,
                    sp.fondos_utilizados
                FROM sesion_fotografica sf
                INNER JOIN cliente c
                    ON sf.cliente_codigo = c.codigo
                LEFT JOIN sesion_retrato sr
                    ON sf.codigo = sr.sesion_codigo
                LEFT JOIN sesion_productos sp
                    ON sf.codigo = sp.sesion_codigo
                WHERE sf.codigo = ?
                """;

        try (
                Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)
        ) {
            sentencia.setString(1, codigo);

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return construirSesion(resultado);
                }
            }

            return null;

        } catch (SQLException ex) {
            throw new PersistenciaException(
                    "No fue posible buscar la sesión fotográfica.",
                    ex
            );
        }
    }

    @Override
    public void insertar(SesionFotografica sesion) {
        String sql = """
                INSERT INTO sesion_fotografica
                    (codigo, descripcion, fecha_registro, estado, cliente_codigo)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);

            try (
                    PreparedStatement sentencia =
                            conexion.prepareStatement(sql)
            ) {
                sentencia.setString(1, sesion.getCodigo());
                sentencia.setString(2, sesion.getDescripcion());
                sentencia.setDate(
                        3,
                        java.sql.Date.valueOf(sesion.getFechaRegistro())
                );
                sentencia.setString(
                        4,
                        sesion.getEstado().name()
                );
                sentencia.setString(
                        5,
                        sesion.getCliente().getCodigo()
                );

                int filas = sentencia.executeUpdate();

                if (filas == 0) {
                    throw new PersistenciaException(
                            "No fue posible registrar la sesión fotográfica."
                    );
                }

                insertarDetalle(conexion, sesion);

                conexion.commit();

            } catch (SQLException | PersistenciaException ex) {
                conexion.rollback();

                if (ex instanceof PersistenciaException persistenciaEx) {
                    throw persistenciaEx;
                }

                throw new PersistenciaException(
                        "No fue posible registrar la sesión fotográfica.",
                        ex
                );
            }

        } catch (SQLException ex) {
            throw new PersistenciaException(
                    "No fue posible registrar la sesión fotográfica.",
                    ex
            );
        }
    }

    @Override
    public void actualizar(SesionFotografica sesion) {
        String sql = """
                UPDATE sesion_fotografica
                SET descripcion = ?,
                    fecha_registro = ?,
                    estado = ?,
                    cliente_codigo = ?
                WHERE codigo = ?
                """;

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);

            try (
                    PreparedStatement sentencia =
                            conexion.prepareStatement(sql)
            ) {
                sentencia.setString(1, sesion.getDescripcion());
                sentencia.setDate(
                        2,
                        java.sql.Date.valueOf(sesion.getFechaRegistro())
                );
                sentencia.setString(
                        3,
                        sesion.getEstado().name()
                );
                sentencia.setString(
                        4,
                        sesion.getCliente().getCodigo()
                );
                sentencia.setString(5, sesion.getCodigo());

                int filas = sentencia.executeUpdate();

                if (filas == 0) {
                    throw new PersistenciaException(
                            "No existe la sesión que se intenta actualizar."
                    );
                }

                eliminarDetalles(conexion, sesion.getCodigo());
                insertarDetalle(conexion, sesion);

                conexion.commit();

            } catch (SQLException | PersistenciaException ex){
                conexion.rollback();

                if (ex instanceof PersistenciaException) {
                    throw (PersistenciaException) ex;
                }

                throw new PersistenciaException(
                        "No fue posible actualizar la sesión fotográfica.",
                        ex
                );
            }

        } catch (SQLException ex) {
            throw new PersistenciaException(
                    "No fue posible actualizar la sesión fotográfica.",
                    ex
            );
        }
    }

    @Override
    public void eliminar(String codigo) {
        String sql = """
                DELETE FROM sesion_fotografica
                WHERE codigo = ?
                """;

        try (
                Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)
        ) {
            sentencia.setString(1, codigo);

            int filas = sentencia.executeUpdate();

            if (filas == 0) {
                throw new PersistenciaException(
                        "No existe la sesión que se intenta eliminar."
                );
            }

        } catch (SQLException ex) {
            throw new PersistenciaException(
                    "No fue posible eliminar la sesión fotográfica.",
                    ex
            );
        }
    }

    private SesionFotografica construirSesion(
            ResultSet resultado
    ) throws SQLException {

        Cliente cliente = new Cliente(
                resultado.getString("cliente_codigo"),
                resultado.getString("cliente_nombre")
        );

        String codigo = resultado.getString("codigo");
        String descripcion = resultado.getString("descripcion");

        LocalDate fechaRegistro =
                resultado.getDate("fecha_registro").toLocalDate();

        EstadoSesion estado = EstadoSesion.valueOf(
                resultado.getString("estado")
        );

        if (resultado.getObject("retrato_codigo") != null) {
            return new SesionRetrato(
                    codigo,
                    descripcion,
                    fechaRegistro,
                    estado,
                    cliente,
                    resultado.getInt("personas_participantes"),
                    resultado.getInt("fotografias_editadas")
            );
        }

        if (resultado.getObject("productos_codigo") != null) {
            return new SesionProductos(
                    codigo,
                    descripcion,
                    fechaRegistro,
                    estado,
                    cliente,
                    resultado.getInt("productos_fotografiados"),
                    resultado.getInt("fondos_utilizados")
            );
        }

        throw new SQLException(
                "La sesión no tiene un tipo asociado."
        );
    }

    private void insertarDetalle(
            Connection conexion,
            SesionFotografica sesion
    ) throws SQLException {

        if (sesion instanceof SesionRetrato retrato) {
            String sql = """
                    INSERT INTO sesion_retrato
                        (
                            sesion_codigo,
                            personas_participantes,
                            fotografias_editadas
                        )
                    VALUES (?, ?, ?)
                    """;

            try (
                    PreparedStatement sentencia =
                            conexion.prepareStatement(sql)
            ) {
                sentencia.setString(
                        1,
                        retrato.getCodigo()
                );
                sentencia.setInt(
                        2,
                        retrato.getPersonasParticipantes()
                );
                sentencia.setInt(
                        3,
                        retrato.getFotografiasEditadas()
                );

                sentencia.executeUpdate();
            }

            return;
        }

        if (sesion instanceof SesionProductos productos) {
            String sql = """
                    INSERT INTO sesion_productos
                        (
                            sesion_codigo,
                            productos_fotografiados,
                            fondos_utilizados
                        )
                    VALUES (?, ?, ?)
                    """;

            try (
                    PreparedStatement sentencia =
                            conexion.prepareStatement(sql)
            ) {
                sentencia.setString(
                        1,
                        productos.getCodigo()
                );
                sentencia.setInt(
                        2,
                        productos.getProductosFotografiados()
                );
                sentencia.setInt(
                        3,
                        productos.getFondosUtilizados()
                );

                sentencia.executeUpdate();
            }

            return;
        }

        throw new PersistenciaException(
                "El tipo de sesión fotográfica no es válido."
        );
    }

    private void eliminarDetalles(
            Connection conexion,
            String codigo
    ) throws SQLException {

        String sqlRetrato = """
                DELETE FROM sesion_retrato
                WHERE sesion_codigo = ?
                """;

        String sqlProductos = """
                DELETE FROM sesion_productos
                WHERE sesion_codigo = ?
                """;

        try (
                PreparedStatement sentencia =
                        conexion.prepareStatement(sqlRetrato)
        ) {
            sentencia.setString(1, codigo);
            sentencia.executeUpdate();
        }

        try (
                PreparedStatement sentencia =
                        conexion.prepareStatement(sqlProductos)
        ) {
            sentencia.setString(1, codigo);
            sentencia.executeUpdate();
        }
    }
}