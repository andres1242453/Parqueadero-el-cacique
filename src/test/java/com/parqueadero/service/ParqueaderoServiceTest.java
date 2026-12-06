package com.parqueadero.service;

import com.parqueadero.exception.CuposAgotadosException;
import com.parqueadero.exception.VehiculoYaIngresadoException;
import com.parqueadero.model.*;
import com.parqueadero.repository.ArchivoErroresRepository;
import com.parqueadero.repository.ArchivoTicketRepository;
import com.parqueadero.repository.ConsecutivoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ParqueaderoServiceTest {

    @TempDir
    Path temp;

    private ParqueaderoService crearService() {
        ArchivoErroresRepository errores = new ArchivoErroresRepository(temp.resolve("errores.log"));
        ArchivoTicketRepository ticketRepo = new ArchivoTicketRepository(temp.resolve("tickets.csv"), errores);
        ConsecutivoRepository consecutivoRepo = new ConsecutivoRepository(temp.resolve("consecutivo.txt"));
        return new ParqueaderoService(ticketRepo, consecutivoRepo);
    }

    @Test
    void registraEntradaYGeneraTicket() throws Exception {
        ParqueaderoService service = crearService();
        Ticket t = service.registrarIngreso("abc-123", TipoVehiculo.CARRO, false, LocalDateTime.of(2026,12,5,8,0));
        assertEquals("T-0001", t.getId());
        assertEquals("ABC123", t.getPlaca());
        assertEquals(1, service.getCarrosOcupados());
    }

    @Test
    void noPermiteDuplicadoActivo() throws Exception {
        ParqueaderoService service = crearService();
        service.registrarIngreso("ABC123", TipoVehiculo.CARRO, false, LocalDateTime.of(2026,12,5,8,0));
        assertThrows(VehiculoYaIngresadoException.class,
                () -> service.registrarIngreso("ABC123", TipoVehiculo.CARRO, false, LocalDateTime.of(2026,12,5,9,0)));
    }

    @Test
    void permiteReingresoDespuesDeSalir() throws Exception {
        ParqueaderoService service = crearService();
        service.registrarIngreso("ABC123", TipoVehiculo.CARRO, false, LocalDateTime.of(2026,12,5,8,0));
        service.confirmarSalida("ABC123", LocalDateTime.of(2026,12,5,9,0), "0");
        Ticket t2 = service.registrarIngreso("ABC123", TipoVehiculo.CARRO, false, LocalDateTime.of(2026,12,5,10,0));
        assertEquals("T-0002", t2.getId());
    }

    @Test
    void camionetaOcupaCupoDeCarroYNoEsElectrica() throws Exception {
        ParqueaderoService service = crearService();
        Ticket t = service.registrarIngreso("AAA111", TipoVehiculo.CAMIONETA, true, LocalDateTime.of(2026,12,5,8,0));
        assertFalse(t.isElectrico());
        assertEquals(1, service.getCarrosOcupados());
        assertEquals(0, service.getMotosOcupadas());
    }

    @Test
    void respetaCupoMotos() throws Exception {
        ParqueaderoService service = crearService();
        for (int i = 1; i <= 25; i++) {
            String placa = String.format("AAA%02dB", i);
            service.registrarIngreso(placa, TipoVehiculo.MOTO, false, LocalDateTime.of(2026,12,5,8,0).plusMinutes(i));
        }
        assertEquals(0, service.getMotosDisponibles());
        assertThrows(CuposAgotadosException.class,
                () -> service.registrarIngreso("ZZZ99Z", TipoVehiculo.MOTO, false, LocalDateTime.of(2026,12,5,9,0)));
    }

    @Test
    void anularLiberaCupoYConservaRegistro() throws Exception {
        ParqueaderoService service = crearService();
        service.registrarIngreso("ABC123", TipoVehiculo.CARRO, false, LocalDateTime.of(2026,12,5,8,0));
        assertEquals(1, service.getCarrosOcupados());
        Ticket anulado = service.anularTicket("ABC123");
        assertEquals(EstadoTicket.ANULADO, anulado.getEstado());
        assertEquals(0, service.getCarrosOcupados());
        assertEquals(BigDecimal.ZERO, anulado.getValor());
        assertEquals(new BigDecimal("0.0"), anulado.getKwh());
        assertNotNull(anulado.getSalida());
    }

    @Test
    void noAnulaTicketCerrado() throws Exception {
        ParqueaderoService service = crearService();
        service.registrarIngreso("ABC123", TipoVehiculo.CARRO, false, LocalDateTime.of(2026,12,5,8,0));
        service.confirmarSalida("ABC123", LocalDateTime.of(2026,12,5,9,0), "0");
        assertThrows(Exception.class, () -> service.anularTicket("ABC123"));
    }

    @Test
    void consecutivoNoSeReutilizaTrasAnulacion() throws Exception {
        ParqueaderoService service = crearService();
        service.registrarIngreso("ABC123", TipoVehiculo.CARRO, false, LocalDateTime.of(2026,12,5,8,0));
        service.anularTicket("ABC123");
        Ticket t2 = service.registrarIngreso("DEF456", TipoVehiculo.CARRO, false, LocalDateTime.of(2026,12,5,9,0));
        assertEquals("T-0002", t2.getId());
    }
}
