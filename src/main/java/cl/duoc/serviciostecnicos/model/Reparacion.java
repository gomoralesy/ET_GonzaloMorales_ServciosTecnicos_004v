package cl.duoc.serviciostecnicos.model;

import java.math.BigDecimal;

public class Reparacion extends ServicioTecnico {

    private BigDecimal tarifaHora;

    public Reparacion(String codigo, String nombre, BigDecimal tarifaHora) {
        super(codigo, nombre);
        this.tarifaHora = tarifaHora;
    }

    public Reparacion(long id, String codigo, String nombre, BigDecimal tarifaHora) {
        super(id, codigo, nombre);
        this.tarifaHora = tarifaHora;
    }

    public BigDecimal getTarifaHora() {
        return tarifaHora;
    }

    public void setTarifaHora(BigDecimal tarifaHora) {
        this.tarifaHora = tarifaHora;
    }

    @Override
    public String obtenerResultado() {
        return ("$"+tarifaHora+"/H.");
    }
}
