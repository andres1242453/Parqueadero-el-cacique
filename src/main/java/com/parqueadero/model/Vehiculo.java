package com.parqueadero.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public abstract class Vehiculo {
    private final String placa;
    private final TipoVehiculo tipo;
    private final boolean electrico;
    private final LocalDateTime fechaIngreso;

    protected Vehiculo(String placa, TipoVehiculo tipo, boolean electrico, LocalDateTime fechaIngreso) {
        this.placa = placa;
        this.tipo = tipo;
        this.electrico = electrico;
        this.fechaIngreso = fechaIngreso;
    }


    public abstract BigDecimal getTarifaFraccion();


    public abstract BigDecimal getMaximoPor24Horas();


    public abstract boolean permiteElectrico();


    public String getTipoNombre() {
        return tipo.getNombre();
    }

    public String getPlaca() {
        return placa;
    }

    public TipoVehiculo getTipo() {
        return tipo;
    }

    public boolean isElectrico() {
        return electrico;
    }

    public LocalDateTime getFechaIngreso() {
        return fechaIngreso;
    }
}
