package cl.duoc.luzdebarrio.model;

public enum EstadoSesion {

    REGISTRADO("Registrado"),
    EN_PROCESO("En proceso"),
    LISTO("Listo"),
    CERRADO("Cerrado");

    private final String descripcion;

    EstadoSesion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
