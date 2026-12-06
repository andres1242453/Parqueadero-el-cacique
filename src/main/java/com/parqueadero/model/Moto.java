package com.parqueadero.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Moto extends Vehiculo {
    public Moto(String placa, boolean electrico, LocalDateTime fechaIngreso) {
        super(placa, TipoVehiculo.MOTO, electrico, fechaIngreso);
    }

    @Override
    public BigDecimal getTarifaFraccion() {
        return BigDecimal.valueOf(TipoVehiculo.MOTO.getTarifaFraccion());
    }

    @Override
    public BigDecimal getMaximoPor24Horas() {
        return BigDecimal.valueOf(TipoVehiculo.MOTO.getMaximo24Horas());
    }

    @Override
    public boolean permiteElectrico() {
        return true;
    }
}
