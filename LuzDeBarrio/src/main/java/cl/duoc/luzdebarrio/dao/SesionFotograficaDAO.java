package cl.duoc.luzdebarrio.dao;

import cl.duoc.luzdebarrio.model.SesionFotografica;

import java.util.List;

public interface SesionFotograficaDAO {

    List<SesionFotografica> obtenerTodas();

    void insertar(SesionFotografica sesion);

    void actualizar(SesionFotografica sesion);

    void eliminar(String codigo);

    SesionFotografica buscarPorCodigo(String codigo);
}