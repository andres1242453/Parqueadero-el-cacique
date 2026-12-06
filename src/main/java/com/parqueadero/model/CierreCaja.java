package com.parqueadero.model;

import java.math.BigDecimal;

public class CierreCaja {
    private final String fecha;
    private int carrosCantidad;
    private BigDecimal carrosValor = BigDecimal.ZERO;
    private int camionetasCantidad;
    private BigDecimal camionetasValor = BigDecimal.ZERO;
    private int motosCantidad;
    private BigDecimal motosValor = BigDecimal.ZERO;
    private BigDecimal energiaKwh = BigDecimal.ZERO;
    private BigDecimal energiaValor = BigDecimal.ZERO;

    public CierreCaja(String fecha) {
        this.fecha = fecha;
    }

    public void agregarCarro(BigDecimal valor) {
        carrosCantidad++;
        carrosValor = carrosValor.add(valor);
    }

    public void agregarCamioneta(BigDecimal valor) {
        camionetasCantidad++;
        camionetasValor = camionetasValor.add(valor);
    }

    public void agregarMoto(BigDecimal valor) {
        motosCantidad++;
        motosValor = motosValor.add(valor);
    }

    public void agregarEnergia(BigDecimal kwh, BigDecimal valor) {
        energiaKwh = energiaKwh.add(kwh);
        energiaValor = energiaValor.add(valor);
    }

    public String getFecha() { return fecha; }
    public int getCarrosCantidad() { return carrosCantidad; }
    public BigDecimal getCarrosValor() { return carrosValor; }
    public int getCamionetasCantidad() { return camionetasCantidad; }
    public BigDecimal getCamionetasValor() { return camionetasValor; }
    public int getMotosCantidad() { return motosCantidad; }
    public BigDecimal getMotosValor() { return motosValor; }
    public BigDecimal getEnergiaKwh() { return energiaKwh; }
    public BigDecimal getEnergiaValor() { return energiaValor; }

    public int getTotalCantidad() {
        return carrosCantidad + camionetasCantidad + motosCantidad;
    }

    public BigDecimal getTotalValor() {
        return carrosValor.add(camionetasValor).add(motosValor);
    }
}
