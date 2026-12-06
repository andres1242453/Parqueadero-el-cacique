package com.parqueadero.service;

import com.parqueadero.model.CierreCaja;
import com.parqueadero.model.EstadoTicket;
import com.parqueadero.model.Ticket;
import com.parqueadero.repository.CierreRepository;
import com.parqueadero.util.FormatoUtil;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public class CierreCajaService {
    private final CierreRepository cierreRepository;

    public CierreCajaService(CierreRepository cierreRepository) {
        this.cierreRepository = cierreRepository;
    }

    public CierreCaja calcularCierre(LocalDate fecha, List<Ticket> tickets) {
        CierreCaja cierre = new CierreCaja(fecha.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        for (Ticket t : tickets) {
            if (t.getEstado() != EstadoTicket.CERRADO) continue;
            if (t.getSalida() == null) continue;
            if (!t.getSalida().toLocalDate().equals(fecha)) continue;

            BigDecimal valor = t.getValor() == null ? BigDecimal.ZERO : t.getValor();
            switch (t.getTipo()) {
                case CARRO:
                    cierre.agregarCarro(valor);
                    break;
                case CAMIONETA:
                    cierre.agregarCamioneta(valor);
                    break;
                case MOTO:
                    cierre.agregarMoto(valor);
                    break;
                default:
                    break;
            }

            if (t.isElectrico() && t.getKwh() != null && t.getKwh().compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal kwh = t.getKwh();
                BigDecimal valorEnergia = kwh.multiply(CobroService.PRECIO_KWH);
                cierre.agregarEnergia(kwh, valorEnergia);
            }
        }
        return cierre;
    }

    public Path generarArchivo(CierreCaja cierre, LocalDate fecha) throws IOException {
        return cierreRepository.guardar(cierre, fecha.format(FormatoUtil.FECHA_ARCHIVO));
    }
}
