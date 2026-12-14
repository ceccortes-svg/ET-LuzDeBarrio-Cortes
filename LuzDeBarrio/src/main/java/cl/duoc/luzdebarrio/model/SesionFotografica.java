package cl.duoc.luzdebarrio.model;

import java.time.LocalDate;

public abstract class SesionFotografica implements IValorizable {

    private final String codigo;
    private String descripcion;
    private final LocalDate fechaRegistro;
    private EstadoSesion estado;
    private Cliente cliente;

    protected SesionFotografica(String codigo, String descripcion, Cliente cliente){
        validarCodigo(codigo);

        this.codigo = codigo;
        setDescripcion(descripcion);
        setCliente(cliente);
        this.fechaRegistro = LocalDate.now();
        this.estado = EstadoSesion.REGISTRADO;
    }

    protected SesionFotografica(String codigo, String descripcion, LocalDate fechaRegistro, EstadoSesion estado, Cliente cliente) {
        validarCodigo(codigo);

        if(fechaRegistro == null) {
            throw new IllegalArgumentException("Se necesita la fecha de registro");
        }

        if(estado == null) {
            throw new IllegalArgumentException("Se necesita el estado de la sesión");
        }

        this.codigo = codigo;
        setDescripcion(descripcion);
        setCliente(cliente);
        this.fechaRegistro = fechaRegistro;
        this.estado = estado;
    }

    private void validarCodigo (String codigo) {
        if(codigo == null || !codigo.matches("^FOT-\\d{4}$")) {
                throw new IllegalArgumentException("El código de la sesión debe usar el formato FOT-0000");
        }
    }

    public String getCodigo() {
    return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException(
                    "Se necesita la descripción de la sesión"
            );
        }

        this.descripcion = descripcion.trim();
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public EstadoSesion getEstado() {
        return estado;
    }

    public void setEstado(EstadoSesion estado) {
        if (estado == null) {
            throw new IllegalArgumentException("Se necesita el estado de la sesión");
        }

        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Se necesita el cliente");
        }

        this.cliente = cliente;
    }

    public abstract String getTipo();
}
