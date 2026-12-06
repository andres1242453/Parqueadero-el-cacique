package com.parqueadero.model;

import java.math.BigDecimal;

public class DetalleCobro {
    private final Ticket ticket;
    private final long minutosTotales;
    private final int fracciones;
    private final int fraccionesNocturnas;
    private final BigDecimal valorParqueo;
    private final BigDecimal descuentoElectrico;
    private final BigDecimal valorEnergia;
    private final BigDecimal subtotal;
    private final BigDecimal total;

    public DetalleCobro(Ticket ticket, long minutosTotales, int fracciones, int fraccionesNocturnas,
                        BigDecimal valorParqueo, BigDecimal descuentoElectrico,
                        BigDecimal valorEnergia, BigDecimal subtotal, BigDecimal total) {
        this.ticket = ticket;
        this.minutosTotales = minutosTotales;
        this.fracciones = fracciones;
        this.fraccionesNocturnas = fraccionesNocturnas;
        this.valorParqueo = valorParqueo;
        this.descuentoElectrico = descuentoElectrico;
        this.valorEnergia = valorEnergia;
        this.subtotal = subtotal;
        this.total = total;
    }

    public Ticket getTicket() { return ticket; }
    public long getMinutosTotales() { return minutosTotales; }
    public int getFracciones() { return fracciones; }
    public int getFraccionesNocturnas() { return fraccionesNocturnas; }
    public BigDecimal getValorParqueo() { return valorParqueo; }
    public BigDecimal getDescuentoElectrico() { return descuentoElectrico; }
    public BigDecimal getValorEnergia() { return valorEnergia; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getTotal() { return total; }

    public String getTiempoFormateado() {
        long horas = minutosTotales / 60;
        long mins = minutosTotales % 60;
        return horas + "h " + mins + "m";
    }
}
