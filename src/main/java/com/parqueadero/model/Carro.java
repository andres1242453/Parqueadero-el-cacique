package com.parqueadero.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Carro extends Vehiculo {
    public Carro(String placa, boolean electrico, LocalDateTime fechaIngreso) {
        super(placa, TipoVehiculo.CARRO, electrico, fechaIngreso);
    }

    @Override
    public BigDecimal getTarifaFraccion() {
        return BigDecimal.valueOf(TipoVehiculo.CARRO.getTarifaFraccion());
    }

    @Override
    public BigDecimal getMaximoPor24Horas() {
        return BigDecimal.valueOf(TipoVehiculo.CARRO.getMaximo24Horas());
    }

    @Override
    public boolean permiteElectrico() {
        return true;
    }
}
