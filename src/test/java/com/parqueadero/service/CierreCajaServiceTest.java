package com.parqueadero.service;

import com.parqueadero.model.*;
import com.parqueadero.repository.ArchivoErroresRepository;
import com.parqueadero.repository.ArchivoTicketRepository;
import com.parqueadero.repository.CierreRepository;
import com.parqueadero.repository.ConsecutivoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CierreCajaServiceTest {

    @TempDir
    Path temp;

    @Test
    void generaCierreConTotales() throws Exception {
        CierreRepository repo = new CierreRepository(temp);
        CierreCajaService service = new CierreCajaService(repo);

        Ticket carro = new Ticket("T-0001", "ABC123", TipoVehiculo.CARRO, false, LocalDateTime.of(2026,12,5,8,0));
        carro.cerrar(LocalDateTime.of(2026,12,5,9,0), new BigDecimal("0.0"), new BigDecimal("4800"));

        Ticket motoElectrica = new Ticket("T-0002", "AAA11B", TipoVehiculo.MOTO, true, LocalDateTime.of(2026,12,5,10,0));
        motoElectrica.cerrar(LocalDateTime.of(2026,12,5,10,30), new BigDecimal("2.0"), new BigDecimal("3000"));

        Ticket anulado = new Ticket("T-0003", "ZZZ999", TipoVehiculo.CAMIONETA, false, LocalDateTime.of(2026,12,5,11,0));
        anulado.anular(LocalDateTime.of(2026,12,5,11,10));

        CierreCaja cierre = service.calcularCierre(LocalDate.of(2026,12,5), List.of(carro, motoElectrica, anulado));
        assertEquals(1, cierre.getCarrosCantidad());
        assertEquals(1, cierre.getMotosCantidad());
        assertEquals(0, cierre.getCamionetasCantidad());
        assertEquals(new BigDecimal("4800"), cierre.getCarrosValor());
        assertEquals(new BigDecimal("3000"), cierre.getMotosValor());
        assertEquals(new BigDecimal("2.0"), cierre.getEnergiaKwh());
        assertEquals(0, new BigDecimal("1800").compareTo(cierre.getEnergiaValor()));
        assertEquals(new BigDecimal("7800"), cierre.getTotalValor());

        Path archivo = service.generarArchivo(cierre, LocalDate.of(2026,12,5));
        assertTrue(Files.exists(archivo));
        String contenido = Files.readString(archivo);
        assertTrue(contenido.contains("CIERRE;05/12/2026"));
        assertTrue(contenido.contains("CARRO;1;4800"));
        assertTrue(contenido.contains("ENERGIA;2.0;1800"));
        assertTrue(contenido.contains("TOTAL;2;7800"));
    }

    @Test
    void generaCierreVacio() throws Exception {
        CierreRepository repo = new CierreRepository(temp);
        CierreCajaService service = new CierreCajaService(repo);
        CierreCaja cierre = service.calcularCierre(LocalDate.of(2026,12,5), List.of());
        Path archivo = service.generarArchivo(cierre, LocalDate.of(2026,12,5));
        String contenido = Files.readString(archivo);
        assertTrue(contenido.contains("CARRO;0;0"));
        assertTrue(contenido.contains("CAMIONETA;0;0"));
        assertTrue(contenido.contains("MOTO;0;0"));
        assertTrue(contenido.contains("ENERGIA;0.0;0"));
        assertTrue(contenido.contains("TOTAL;0;0"));
    }
}
