package cl.duoc.luzdebarrio.model;

public class Cliente {

    private String codigo;
    private String nombre;

    public Cliente(String codigo, String nombre) {
        setCodigo(codigo);
        setNombre(nombre);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) throws IllegalArgumentException {
        if(codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Se necesita el código del cliente");
        }
        this.codigo = codigo.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws IllegalArgumentException {
        if(nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("Se necesita el nombre del cliente");
        }
        this.nombre = nombre.trim();
    }

    @Override
    public String toString() {
        return nombre;
    }
}
