package com.parqueadero.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Camioneta extends Vehiculo {
    public Camioneta(String placa, LocalDateTime fechaIngreso) {

        super(placa, TipoVehiculo.CAMIONETA, false, fechaIngreso);
    }

    @Override
    public BigDecimal getTarifaFraccion() {
        return BigDecimal.valueOf(TipoVehiculo.CAMIONETA.getTarifaFraccion());
    }

    @Override
    public BigDecimal getMaximoPor24Horas() {
        return BigDecimal.valueOf(TipoVehiculo.CAMIONETA.getMaximo24Horas());
    }

    @Override
    public boolean permiteElectrico() {
        return false;
    }
}
