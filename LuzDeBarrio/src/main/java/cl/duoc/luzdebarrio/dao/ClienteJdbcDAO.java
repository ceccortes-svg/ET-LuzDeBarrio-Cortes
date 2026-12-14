package cl.duoc.luzdebarrio.dao;

import cl.duoc.luzdebarrio.config.ConexionBD;
import cl.duoc.luzdebarrio.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteJdbcDAO implements ClienteDAO {

    @Override
    public List<Cliente> obtenerTodos() {
        String sql = """
                SELECT codigo, nombre
                FROM cliente
                ORDER BY nombre
                """;

        List<Cliente> clientes = new ArrayList<>();

        try (
                Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                ResultSet resultado = sentencia.executeQuery()
        ) {
            while (resultado.next()) {
                Cliente cliente = new Cliente(
                        resultado.getString("codigo"),
                        resultado.getString("nombre")
                );

                clientes.add(cliente);
            }

            return clientes;

        } catch (SQLException ex) {
            throw new PersistenciaException(
                    "No fue posible obtener los clientes.",
                    ex
            );
        }
    }

    @Override
    public Cliente buscarPorCodigo(String codigo) {
        String sql = """
                SELECT codigo, nombre
                FROM cliente
                WHERE codigo = ?
                """;

        try (
                Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)
        ) {
            sentencia.setString(1, codigo);

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return new Cliente(
                            resultado.getString("codigo"),
                            resultado.getString("nombre")
                    );
                }
            }

            return null;

        } catch (SQLException ex) {
            throw new PersistenciaException(
                    "No fue posible buscar el cliente.",
                    ex
            );
        }
    }

    @Override
    public void insertar(Cliente cliente) {
        String sql = """
                INSERT INTO cliente (codigo, nombre)
                VALUES (?, ?)
                """;

        try (
                Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)
        ) {
            sentencia.setString(1, cliente.getCodigo());
            sentencia.setString(2, cliente.getNombre());

            int filas = sentencia.executeUpdate();

            if (filas == 0) {
                throw new PersistenciaException(
                        "No fue posible registrar el cliente."
                );
            }

        } catch (SQLException ex) {
            throw new PersistenciaException(
                    "No fue posible registrar el cliente.",
                    ex
            );
        }
    }
}