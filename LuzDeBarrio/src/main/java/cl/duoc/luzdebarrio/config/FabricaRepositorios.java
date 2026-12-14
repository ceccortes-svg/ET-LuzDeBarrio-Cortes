package cl.duoc.luzdebarrio.config;

import cl.duoc.luzdebarrio.dao.ClienteJdbcDAO;
import cl.duoc.luzdebarrio.dao.SesionFotograficaJdbcDAO;
import cl.duoc.luzdebarrio.repository.ClienteRepositorio;
import cl.duoc.luzdebarrio.repository.SesionFotograficaRepositorio;

public final class FabricaRepositorios {

    private FabricaRepositorios() {
    }

    public static ClienteRepositorio crearClienteRepositorio() {
        return new ClienteRepositorio(new ClienteJdbcDAO());
    }

    public static SesionFotograficaRepositorio crearSesionRepositorio() {
        return new SesionFotograficaRepositorio(new SesionFotograficaJdbcDAO());
    }
}
