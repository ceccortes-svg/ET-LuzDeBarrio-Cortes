package cl.duoc.luzdebarrio.repository;

import cl.duoc.luzdebarrio.dao.SesionFotograficaDAO;
import cl.duoc.luzdebarrio.model.Cliente;
import cl.duoc.luzdebarrio.model.EstadoSesion;
import cl.duoc.luzdebarrio.model.SesionFotografica;

import java.util.List;

public class SesionFotograficaRepositorio {

    private static final int MAX_SESIONES_POR_CLIENTE = 5;

    private final SesionFotograficaDAO sesionDAO;

    public SesionFotograficaRepositorio(SesionFotograficaDAO sesionDAO) {
        if (sesionDAO == null) {
            throw new IllegalArgumentException("El DAO de sesiones no puede ser nulo.");
        }
        this.sesionDAO = sesionDAO;
    }

    public List<SesionFotografica> obtenerTodas() {
        return sesionDAO.obtenerTodas();
    }

    public List<SesionFotografica> obtenerTodas(Cliente cliente) {
        if (cliente == null) {
            return List.of();
        }
        return sesionDAO.obtenerTodas()
                .stream()
                .filter(sesion -> sesion.getCliente().getCodigo().equals(cliente.getCodigo()))
                .toList();
    }

    public List<SesionFotografica> obtenerTodas(EstadoSesion estado) {
        if (estado == null) {
            return obtenerTodas();
        }
        return sesionDAO.obtenerTodas()
                .stream()
                .filter(sesion -> sesion.getEstado() == estado)
                .toList();
    }

    public SesionFotografica buscarPorCodigo(String codigo) {
        return sesionDAO.buscarPorCodigo(codigo);
    }

    public boolean existeCodigo(String codigo) {
        return sesionDAO.buscarPorCodigo(codigo) != null;
    }

    public long contarPorCliente(String codigoCliente) {
        return sesionDAO.obtenerTodas()
                .stream()
                .filter(sesion -> sesion.getCliente().getCodigo().equals(codigoCliente))
                .count();
    }

    public void registrar(SesionFotografica sesion) {
        if (sesion == null) {
            throw new IllegalArgumentException("La sesión fotográfica no puede ser nula.");
        }
        if (existeCodigo(sesion.getCodigo())) {
            throw new IllegalArgumentException("Ya existe una sesión con ese código.");
        }
        validarLimitePorCliente(sesion.getCliente());
        sesionDAO.insertar(sesion);
    }

    public void actualizar(SesionFotografica sesion) {
        if (sesion == null) {
            throw new IllegalArgumentException("La sesión fotográfica no puede ser nula.");
        }
        SesionFotografica existente = sesionDAO.buscarPorCodigo(sesion.getCodigo());
        if (existente != null
                && !existente.getCliente().getCodigo().equals(sesion.getCliente().getCodigo())) {
            validarLimitePorCliente(sesion.getCliente());
        }
        sesionDAO.actualizar(sesion);
    }

    public void eliminar(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Debes indicar el código de la sesión a eliminar.");
        }
        sesionDAO.eliminar(codigo);
    }

    private void validarLimitePorCliente(Cliente cliente) {
        int sesionesActuales = obtenerTodas(cliente).size();
        if (sesionesActuales >= MAX_SESIONES_POR_CLIENTE) {
            throw new IllegalArgumentException(
                    "El cliente " + cliente.getNombre()
                            + " ya alcanzó el límite máximo de "
                            + MAX_SESIONES_POR_CLIENTE + " sesiones registradas."
            );
        }
    }
}