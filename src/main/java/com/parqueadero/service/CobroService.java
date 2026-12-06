package com.parqueadero.service;

import com.parqueadero.exception.CargaElectricaInvalidaException;
import com.parqueadero.exception.FechaInvalidaException;
import com.parqueadero.interfaces.Calculable;
import com.parqueadero.model.DetalleCobro;
import com.parqueadero.model.Ticket;
import com.parqueadero.model.TipoVehiculo;
import com.parqueadero.util.ValidacionUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

public class CobroService implements Calculable {

    public static final int MINUTOS_FRACCION = 15;
    public static final int MINUTOS_GRACIA = 10;
    public static final BigDecimal RECARGO_NOCTURNO = new BigDecimal("0.20");
    public static final BigDecimal DESCUENTO_ELECTRICO = new BigDecimal("0.50");
    public static final BigDecimal PRECIO_KWH = new BigDecimal("900");

    @Override
    public DetalleCobro calcular(Ticket ticket, LocalDateTime salida, BigDecimal kwh) {
        if (salida == null || salida.isBefore(ticket.getIngreso())) {
            throw new IllegalArgumentException("La fecha de salida no es válida.");
        }

        BigDecimal kwhSeguro = (ticket.isElectrico() && kwh != null) ? kwh : BigDecimal.ZERO.setScale(1);
        long minutosTotales = Math.max(0, Duration.between(ticket.getIngreso(), salida).toMinutes());

        BigDecimal valorParqueo = BigDecimal.ZERO;
        int fracciones = 0;
        int fraccionesNocturnas = 0;

        if (minutosTotales > MINUTOS_GRACIA) {
            fracciones = (int) Math.ceil((double) minutosTotales / MINUTOS_FRACCION);
            ResultadoFracciones r = calcularPorFracciones(ticket.getIngreso(), fracciones, ticket.getTipo());
            valorParqueo = r.total;
            fraccionesNocturnas = r.nocturnas;
        }

        BigDecimal descuento = BigDecimal.ZERO;
        if (ticket.isElectrico() && ticket.getTipo() != TipoVehiculo.CAMIONETA) {
            descuento = valorParqueo.multiply(DESCUENTO_ELECTRICO);
            valorParqueo = valorParqueo.subtract(descuento);
        }

        BigDecimal valorEnergia = kwhSeguro.multiply(PRECIO_KWH);
        BigDecimal subtotal = valorParqueo.add(valorEnergia);
        BigDecimal total = redondearCincuenta(subtotal);

        ticket.setKwh(kwhSeguro);
        return new DetalleCobro(ticket, minutosTotales, fracciones, fraccionesNocturnas,
                valorParqueo, descuento, valorEnergia, subtotal, total);
    }

    private ResultadoFracciones calcularPorFracciones(LocalDateTime ingreso, int fracciones, TipoVehiculo tipo) {
        BigDecimal tarifa = BigDecimal.valueOf(tipo.getTarifaFraccion());
        BigDecimal maximo24 = BigDecimal.valueOf(tipo.getMaximo24Horas());
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal acumuladoBloque = BigDecimal.ZERO;
        int nocturnas = 0;

        for (int i = 0; i < fracciones; i++) {
            if (i > 0 && (i * MINUTOS_FRACCION) % (24 * 60) == 0) {
                acumuladoBloque = BigDecimal.ZERO;
            }
            LocalDateTime inicio = ingreso.plusMinutes((long) i * MINUTOS_FRACCION);
            BigDecimal valor = tarifa;
            if (esNocturna(inicio)) {
                valor = tarifa.add(tarifa.multiply(RECARGO_NOCTURNO));
                nocturnas++;
            }
            if (acumuladoBloque.compareTo(maximo24) < 0) {
                BigDecimal cobro = valor.min(maximo24.subtract(acumuladoBloque));
                total = total.add(cobro);
                acumuladoBloque = acumuladoBloque.add(cobro);
            }
        }
        return new ResultadoFracciones(total, nocturnas);
    }

    public boolean esNocturna(LocalDateTime inicioFraccion) {
        int hora = inicioFraccion.getHour();
        return hora >= 22 || hora < 6;
    }

    public void validarSalida(LocalDateTime ingreso, LocalDateTime salida) throws FechaInvalidaException {
        if (salida == null) {
            throw new FechaInvalidaException("Debe ingresar la fecha y hora de salida.");
        }
        if (salida.isBefore(ingreso)) {
            throw new FechaInvalidaException("La fecha de salida no puede ser anterior a la entrada.");
        }
    }

    public BigDecimal validarKwh(String entrada, boolean electrico, TipoVehiculo tipo) throws CargaElectricaInvalidaException {
        return ValidacionUtil.validarKwh(entrada, electrico, tipo);
    }

    public static BigDecimal redondearCincuenta(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) return BigDecimal.ZERO;
        BigDecimal cincuenta = new BigDecimal("50");
        BigDecimal resto = valor.remainder(cincuenta);
        return resto.compareTo(BigDecimal.ZERO) == 0 ? valor : valor.add(cincuenta.subtract(resto));
    }

    private static class ResultadoFracciones {
        final BigDecimal total;
        final int nocturnas;

        ResultadoFracciones(BigDecimal total, int nocturnas) {
            this.total = total;
            this.nocturnas = nocturnas;
        }
    }
}
