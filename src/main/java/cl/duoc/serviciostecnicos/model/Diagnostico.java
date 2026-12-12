package cl.duoc.serviciostecnicos.model;

import java.math.BigDecimal;

public class Diagnostico extends ServicioTecnico{

    private BigDecimal precioFijo;

    public Diagnostico(long id, String codigo, String nombre, BigDecimal precioFijo) {
        super(id, codigo, nombre);
        this.precioFijo = precioFijo;
    }

    public Diagnostico(String codigo, String nombre, BigDecimal precioFijo) {
        super(codigo, nombre);
        this.precioFijo = precioFijo;
    }

    public BigDecimal getPrecioFijo() {
        return precioFijo;
    }

    public void setPrecioFijo(BigDecimal precioFijo) {
        this.precioFijo = precioFijo;
    }

    @Override
    public String obtenerResultado() {
        return ("$"+precioFijo+" fijo.");
    }
}