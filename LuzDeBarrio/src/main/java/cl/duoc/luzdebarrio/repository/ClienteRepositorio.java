package cl.duoc.luzdebarrio.repository;

import cl.duoc.luzdebarrio.dao.ClienteDAO;
import cl.duoc.luzdebarrio.model.Cliente;

import java.util.List;

public class ClienteRepositorio {

    private final ClienteDAO clienteDAO;

    public ClienteRepositorio(ClienteDAO clienteDAO) {
        if (clienteDAO == null) {
            throw new IllegalArgumentException("El DAO de cliente no puede ser nulo.");
        }
        this.clienteDAO = clienteDAO;
    }

    public List<Cliente> obtenerTodos() {
        return clienteDAO.obtenerTodos();
    }

    public Cliente buscarPorCodigo(String codigo) {
        return clienteDAO.buscarPorCodigo(codigo);
    }

    public void registrar(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo.");
        }
        if (clienteDAO.buscarPorCodigo(cliente.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe un cliente con ese código.");
        }
        clienteDAO.insertar(cliente);
    }
}