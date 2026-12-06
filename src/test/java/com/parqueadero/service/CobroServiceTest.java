package com.parqueadero.service;

import com.parqueadero.model.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class CobroServiceTest {

    private final CobroService cobroService = new CobroService();

    private LocalDateTime dt(int y, int m, int d, int h, int min) {
        return LocalDateTime.of(y, m, d, h, min);
    }

    @Test
    void caso1_carro10MinutosGratis() {
        Ticket t = new Ticket("T-0001", "ABC123", TipoVehiculo.CARRO, false, dt(2026,12,5,7,0));
        DetalleCobro d = cobroService.calcular(t, dt(2026,12,5,7,10), BigDecimal.ZERO);
        assertEquals(0, d.getTotal().intValue());
        assertEquals(0, d.getFracciones());
    }

    @Test
    void caso2_carro100Minutos() {
        Ticket t = new Ticket("T-0002", "ABC123", TipoVehiculo.CARRO, false, dt(2026,12,5,7,30));
        DetalleCobro d = cobroService.calcular(t, dt(2026,12,5,9,10), BigDecimal.ZERO);
        // 100 min > 10 => 7 fracciones * 1200 = 8400
        assertEquals(8400, d.getTotal().intValue());
        assertEquals(7, d.getFracciones());
    }

    @Test
    void caso3_motoNocturna() {
        Ticket t = new Ticket("T-0003", "ABC12D", TipoVehiculo.MOTO, false, dt(2026,12,5,21,50));
        DetalleCobro d = cobroService.calcular(t, dt(2026,12,5,22,20), BigDecimal.ZERO);
        // 30 min => 2 fracciones. 1 diurna 600 + 1 nocturna 720 = 1320, redondeo final => 1350
        assertEquals(2, d.getFracciones());
        assertEquals(1, d.getFraccionesNocturnas());
        assertEquals(1350, d.getTotal().intValue());
    }

    @Test
    void caso4_carroElectricoConEnergia() {
        Ticket t = new Ticket("T-0004", "ABC123", TipoVehiculo.CARRO, true, dt(2026,12,5,10,0));
        DetalleCobro d = cobroService.calcular(t, dt(2026,12,5,12,15), new BigDecimal("12.5"));
        // 135 min => 9 fracciones * 1200 = 10800
        // descuento 50% = 5400, parqueo con descuento = 5400
        // energia 12.5*900 = 11250
        // total = 16650
        assertEquals(9, d.getFracciones());
        assertEquals(5400, d.getValorParqueo().intValue());
        assertEquals(5400, d.getDescuentoElectrico().intValue());
        assertEquals(11250, d.getValorEnergia().intValue());
        assertEquals(16650, d.getTotal().intValue());
    }

    @Test
    void recargoNocturnoSeEvaluaPorInicioDeFraccion() {
        // 21:50 inicio: fracción 0 inicia 21:50 (diurna), fracción 1 inicia 22:05 (nocturna)
        Ticket t = new Ticket("T-0010", "AAA11B", TipoVehiculo.MOTO, false, dt(2026,12,5,21,50));
        DetalleCobro d = cobroService.calcular(t, dt(2026,12,5,22,20), BigDecimal.ZERO);
        assertEquals(1, d.getFraccionesNocturnas());
    }

    @Test
    void descuentoElectricoNoAplicaAEnergia() {
        Ticket t = new Ticket("T-0011", "AAA111", TipoVehiculo.CARRO, true, dt(2026,12,5,10,0));
        DetalleCobro d = cobroService.calcular(t, dt(2026,12,5,10,20), new BigDecimal("10.0"));
        // 20 min => 2 fracciones * 1200 = 2400, descuento 1200, parqueo 1200, energia 9000, total 10200
        assertEquals(1200, d.getValorParqueo().intValue());
        assertEquals(9000, d.getValorEnergia().intValue());
        assertEquals(10200, d.getTotal().intValue());
    }

    @Test
    void aplicaMaximoPorCada24Horas() {
        // Carro: max 25000 por 24h. 24h = 96 fracciones * 1200 = 115200, pero tope 25000.
        Ticket t = new Ticket("T-0013", "CCC333", TipoVehiculo.CARRO, false, dt(2026,12,5,8,0));
        DetalleCobro d = cobroService.calcular(t, dt(2026,12,6,8,0), BigDecimal.ZERO);
        assertEquals(25000, d.getTotal().intValue());
    }

    @Test
    void aplicaMaximoPorCadaBloqueDe24HorasEnEstadiaLarga() {
        // 48 horas exactas => 2 bloques de 24h => 50000
        Ticket t = new Ticket("T-0014", "CCC444", TipoVehiculo.CARRO, false, dt(2026,12,5,8,0));
        DetalleCobro d = cobroService.calcular(t, dt(2026,12,7,8,0), BigDecimal.ZERO);
        assertEquals(50000, d.getTotal().intValue());
    }

    @Test
    void estadiaMayorA24HorasConHorasExtra() {
        // 25 horas: primer bloque 24h => 25000 (max). hora extra = 4 fracciones *1200 = 4800. Total 29800
        Ticket t = new Ticket("T-0015", "CCC555", TipoVehiculo.CARRO, false, dt(2026,12,5,8,0));
        DetalleCobro d = cobroService.calcular(t, dt(2026,12,6,9,0), BigDecimal.ZERO);
        assertEquals(29800, d.getTotal().intValue());
    }
}
