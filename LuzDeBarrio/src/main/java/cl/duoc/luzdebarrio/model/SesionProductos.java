package cl.duoc.luzdebarrio.model;

import java.time.LocalDate;

public class SesionProductos extends SesionFotografica {

    private static final double VALOR_BASE = 15000;
    private static final double VALOR_PRODUCTO = 3500;
    private static final double VALOR_FONDO = 2000;

    private int productosFotografiados;
    private int fondosUtilizados;

    public SesionProductos(
            String codigo,
            String descripcion,
            Cliente cliente,
            int productosFotografiados,
            int fondosUtilizados
    ) {
        super(codigo, descripcion, cliente);
        setProductosFotografiados(productosFotografiados);
        setFondosUtilizados(fondosUtilizados);
    }

    public SesionProductos(
            String codigo,
            String descripcion,
            LocalDate fechaRegistro,
            EstadoSesion estado,
            Cliente cliente,
            int productosFotografiados,
            int fondosUtilizados
    ) {
        super(codigo, descripcion, fechaRegistro, estado, cliente);
        setProductosFotografiados(productosFotografiados);
        setFondosUtilizados(fondosUtilizados);
    }

    public int getProductosFotografiados() {
        return productosFotografiados;
    }

    public void setProductosFotografiados(int productosFotografiados) {
        if (productosFotografiados < 1 || productosFotografiados > 20) {
            throw new IllegalArgumentException(
                    "La cantidad de productos fotografiados debe estar entre 1 y 20."
            );
        }

        this.productosFotografiados = productosFotografiados;
    }

    public int getFondosUtilizados() {
        return fondosUtilizados;
    }

    public void setFondosUtilizados(int fondosUtilizados) {
        if (fondosUtilizados < 1 || fondosUtilizados > 4) {
            throw new IllegalArgumentException(
                    "La cantidad de fondos utilizados debe estar entre 1 y 4."
            );
        }

        this.fondosUtilizados = fondosUtilizados;
    }

    @Override
    public double calcularValor() {
        return VALOR_BASE
                + (VALOR_PRODUCTO * productosFotografiados)
                + (VALOR_FONDO * fondosUtilizados);
    }

    @Override
    public String getTipo() {
        return "Productos";
    }
}