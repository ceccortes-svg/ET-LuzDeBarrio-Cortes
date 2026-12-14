package cl.duoc.luzdebarrio.dao;

import cl.duoc.luzdebarrio.model.Cliente;

import java.util.List;

public interface ClienteDAO {

    List<Cliente> obtenerTodos();

    Cliente buscarPorCodigo(String codigo);

    void insertar(Cliente cliente);
}