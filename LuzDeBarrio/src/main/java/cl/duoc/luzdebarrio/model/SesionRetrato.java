package cl.duoc.luzdebarrio.model;

import java.time.LocalDate;

public class SesionRetrato extends SesionFotografica {

    private static final double VALOR_BASE = 18000;
    private static final double VALOR_PERSONA = 4000;
    private static final double VALOR_FOTOGRAFIA_EDITADA = 1000;

    private int personasParticipantes;
    private int fotografiasEditadas;

    public SesionRetrato(
            String codigo,
            String descripcion,
            Cliente cliente,
            int personasParticipantes,
            int fotografiasEditadas
    ) {
        super(codigo, descripcion, cliente);
        setPersonasParticipantes(personasParticipantes);
        setFotografiasEditadas(fotografiasEditadas);
    }

    public SesionRetrato(
            String codigo,
            String descripcion,
            LocalDate fechaRegistro,
            EstadoSesion estado,
            Cliente cliente,
            int personasParticipantes,
            int fotografiasEditadas
    ) {
        super(codigo, descripcion, fechaRegistro, estado, cliente);
        setPersonasParticipantes(personasParticipantes);
        setFotografiasEditadas(fotografiasEditadas);
    }

    public int getPersonasParticipantes() {
        return personasParticipantes;
    }

    public void setPersonasParticipantes(int personasParticipantes) {
        if (personasParticipantes < 1 || personasParticipantes > 8) {
            throw new IllegalArgumentException(
                    "La cantidad de personas debe estar entre 1 y 8."
            );
        }

        this.personasParticipantes = personasParticipantes;
    }

    public int getFotografiasEditadas() {
        return fotografiasEditadas;
    }

    public void setFotografiasEditadas(int fotografiasEditadas) {
        if (fotografiasEditadas < 1 || fotografiasEditadas > 20) {
            throw new IllegalArgumentException(
                    "La cantidad de fotografías editadas debe estar entre 1 y 20."
            );
        }

        this.fotografiasEditadas = fotografiasEditadas;
    }

    @Override
    public double calcularValor() {
        return VALOR_BASE
                + (VALOR_PERSONA * personasParticipantes)
                + (VALOR_FOTOGRAFIA_EDITADA * fotografiasEditadas);
    }

    @Override
    public String getTipo() {
        return "Retrato";
    }
}