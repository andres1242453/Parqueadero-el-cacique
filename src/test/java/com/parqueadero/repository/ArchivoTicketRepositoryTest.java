package com.parqueadero.repository;

import com.parqueadero.model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ArchivoTicketRepositoryTest {

    @TempDir
    Path temp;

    private LocalDateTime dt(int y, int m, int d, int h, int min) {
        return LocalDateTime.of(y, m, d, h, min);
    }

    @Test
    void guardaYCargaTickets() throws Exception {
        Path ruta = temp.resolve("tickets.csv");
        ArchivoErroresRepository errores = new ArchivoErroresRepository(temp.resolve("errores.log"));
        ArchivoTicketRepository repo = new ArchivoTicketRepository(ruta, errores);

        Ticket t = new Ticket("T-0001", "ABC123", TipoVehiculo.CARRO, false, dt(2026,12,4,7,30));
        t.cerrar(dt(2026,12,4,9,10), new BigDecimal("0.0"), new BigDecimal("8400"));
        repo.guardar(List.of(t));

        CargaTicketsResult carga = repo.cargar();
        assertEquals(1, carga.getTickets().size());
        Ticket leido = carga.getTickets().get(0);
        assertEquals("T-0001", leido.getId());
        assertEquals("ABC123", leido.getPlaca());
        assertEquals(EstadoTicket.CERRADO, leido.getEstado());
        assertEquals(new BigDecimal("8400"), leido.getValor());
    }

    @Test
    void descartaLineaDanadaYConservaConsecutivo() throws Exception {
        Path ruta = temp.resolve("tickets.csv");
        Files.writeString(ruta, "ID;PLACA;TIPO;ELECTRICO;INGRESO;SALIDA;KWH;VALOR;ESTADO\n"
                + "T-0001;ABC123;CARRO;N;04/12/2026 07:30;04/12/2026 09:10;0.0;8400;CERRADO\n"
                + "T-0002;MALA;LINEA;ROTA\n"
                + "T-0003;XYZ789;MOTO;N;04/12/2026 10:00;-;-;-;ACTIVO\n");
        ArchivoErroresRepository errores = new ArchivoErroresRepository(temp.resolve("errores.log"));
        ArchivoTicketRepository repo = new ArchivoTicketRepository(ruta, errores);

        CargaTicketsResult carga = repo.cargar();
        assertEquals(2, carga.getTickets().size());
        assertEquals(3, carga.getMaxConsecutivoDetectado()); // no reutilizar T-0002 dañado
        assertTrue(Files.exists(temp.resolve("errores.log")));
        String log = Files.readString(temp.resolve("errores.log"));
        assertTrue(log.contains("línea 3"));
    }

    @Test
    void encabezadoInvalidoRenombraArchivo() throws Exception {
        Path ruta = temp.resolve("tickets.csv");
        Files.writeString(ruta, "MALO;ENCABEZADO\nT-0001;ABC123;CARRO;N;04/12/2026 07:30;-;-;-;ACTIVO\n");
        ArchivoErroresRepository errores = new ArchivoErroresRepository(temp.resolve("errores.log"));
        ArchivoTicketRepository repo = new ArchivoTicketRepository(ruta, errores);

        CargaTicketsResult carga = repo.cargar();
        assertTrue(carga.getTickets().isEmpty());
        assertFalse(carga.getAdvertencias().isEmpty());
        // debe existir archivo renombrado
        boolean hayRespaldo = Files.list(temp).anyMatch(p -> p.getFileName().toString().startsWith("tickets_invalido_"));
        assertTrue(hayRespaldo);
        // nuevo archivo con encabezado correcto
        String nuevo = Files.readString(ruta);
        assertTrue(nuevo.startsWith("ID;PLACA;TIPO;ELECTRICO;INGRESO;SALIDA;KWH;VALOR;ESTADO"));
    }
}
