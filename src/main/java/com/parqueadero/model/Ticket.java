package com.parqueadero.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Ticket {
    private final String id;
    private final String placa;
    private final TipoVehiculo tipo;
    private final boolean electrico;
    private final LocalDateTime ingreso;
    private LocalDateTime salida;
    private BigDecimal kwh;
    private BigDecimal valor;
    private EstadoTicket estado;

    public Ticket(String id, String placa, TipoVehiculo tipo, boolean electrico, LocalDateTime ingreso) {
        this.id = id;
        this.placa = placa;
        this.tipo = tipo;
        this.electrico = electrico;
        this.ingreso = ingreso;
        this.estado = EstadoTicket.ACTIVO;
    }

    public String getId() { return id; }
    public String getPlaca() { return placa; }
    public TipoVehiculo getTipo() { return tipo; }
    public boolean isElectrico() { return electrico; }
    public LocalDateTime getIngreso() { return ingreso; }
    public LocalDateTime getSalida() { return salida; }
    public BigDecimal getKwh() { return kwh; }
    public BigDecimal getValor() { return valor; }
    public EstadoTicket getEstado() { return estado; }

    public void setSalida(LocalDateTime salida) { this.salida = salida; }
    public void setKwh(BigDecimal kwh) { this.kwh = kwh; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public void setEstado(EstadoTicket estado) { this.estado = estado; }

    public boolean isActivo() {
        return estado == EstadoTicket.ACTIVO;
    }


    public void cerrar(LocalDateTime salida, BigDecimal kwh, BigDecimal valorTotal) {
        this.salida = salida;
        this.kwh = kwh;
        this.valor = valorTotal;
        this.estado = EstadoTicket.CERRADO;
    }


    public void anular(LocalDateTime fechaAnulacion) {
        this.salida = fechaAnulacion;
        this.kwh = BigDecimal.ZERO.setScale(1);
        this.valor = BigDecimal.ZERO;
        this.estado = EstadoTicket.ANULADO;
    }
}
