package com.parqueadero.repository;

import com.parqueadero.model.EstadoTicket;
import com.parqueadero.model.Ticket;
import com.parqueadero.model.TipoVehiculo;
import com.parqueadero.util.FormatoUtil;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ArchivoTicketRepository {
    public static final String HEADER = "ID;PLACA;TIPO;ELECTRICO;INGRESO;SALIDA;KWH;VALOR;ESTADO";
    private static final Pattern TICKET_ID_PATTERN = Pattern.compile("T-(\\d+)", Pattern.CASE_INSENSITIVE);

    private final Path ruta;
    private final ArchivoErroresRepository erroresRepository;

    public ArchivoTicketRepository(Path ruta, ArchivoErroresRepository erroresRepository) {
        this.ruta = ruta;
        this.erroresRepository = erroresRepository;
    }

    public synchronized CargaTicketsResult cargar() {
        List<Ticket> tickets = new ArrayList<>();
        List<String> advertencias = new ArrayList<>();
        int maxConsecutivo = 0;
        try {
            Files.createDirectories(ruta.getParent());
            if (!Files.exists(ruta)) {
                guardar(new ArrayList<>());
                return new CargaTicketsResult(tickets, advertencias, 0);
            }

            List<String> lineas = Files.readAllLines(ruta, StandardCharsets.UTF_8);
            int indiceEncabezado = -1;
            for (int i = 0; i < lineas.size(); i++) {
                String trimmed = lineas.get(i) == null ? "" : lineas.get(i).trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) continue;
                indiceEncabezado = i;
                if (!trimmed.equals(HEADER)) {
                    String nuevoNombre = "tickets_invalido_" + LocalDateTime.now().format(FormatoUtil.FECHA_HORA_ARCHIVO) + ".csv";
                    Path respaldo = ruta.resolveSibling(nuevoNombre);
                    Files.move(ruta, respaldo, StandardCopyOption.REPLACE_EXISTING);
                    String msg = "El encabezado de tickets.csv era inválido. Se renombró el archivo original a " + nuevoNombre + " y se creó uno nuevo.";
                    advertencias.add(msg);
                    erroresRepository.registrar("tickets.csv: encabezado inválido. Archivo renombrado a " + nuevoNombre);
                    guardar(new ArrayList<>());
                    return new CargaTicketsResult(tickets, advertencias, 0);
                }
                break;
            }

            if (indiceEncabezado == -1) {
                guardar(new ArrayList<>());
                return new CargaTicketsResult(tickets, advertencias, 0);
            }

            for (int i = indiceEncabezado + 1; i < lineas.size(); i++) {
                String raw = lineas.get(i);
                int numeroLinea = i + 1;
                String trimmed = raw == null ? "" : raw.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) continue;
                maxConsecutivo = Math.max(maxConsecutivo, extraerConsecutivo(trimmed));
                try {
                    tickets.add(parsearLinea(trimmed));
                } catch (Exception e) {
                    String motivo = e.getMessage() == null ? "línea inválida" : e.getMessage();
                    erroresRepository.registrar("tickets.csv línea " + numeroLinea + ": " + motivo + " | Contenido: " + trimmed);
                    advertencias.add("Se descartó la línea " + numeroLinea + " de tickets.csv: " + motivo);
                }
            }
        } catch (Exception e) {
            advertencias.add("No se pudo leer tickets.csv: " + e.getMessage());
            erroresRepository.registrar("tickets.csv: error al leer el archivo: " + e.getMessage());
        }
        return new CargaTicketsResult(tickets, advertencias, maxConsecutivo);
    }

    private Ticket parsearLinea(String linea) {
        String[] partes = linea.split(";", -1);
        if (partes.length != 9) throw new IllegalArgumentException("se esperaban 9 columnas y se encontraron " + partes.length);

        String id = partes[0].trim();
        String placa = partes[1].trim();
        TipoVehiculo tipo = TipoVehiculo.valueOf(partes[2].trim().toUpperCase());
        String electricoTxt = partes[3].trim().toUpperCase();
        LocalDateTime ingreso = FormatoUtil.parsearFechaHora(partes[4].trim());
        String salidaTxt = partes[5].trim();
        String kwhTxt = partes[6].trim();
        String valorTxt = partes[7].trim();
        EstadoTicket estado = EstadoTicket.valueOf(partes[8].trim().toUpperCase());

        if (!id.matches("T-\\d{4,}")) throw new IllegalArgumentException("ID de ticket inválido");
        if (!electricoTxt.equals("S") && !electricoTxt.equals("N")) throw new IllegalArgumentException("valor eléctrico inválido (use S o N)");
        boolean electrico = electricoTxt.equals("S");
        if (tipo == TipoVehiculo.CAMIONETA && electrico) throw new IllegalArgumentException("una camioneta no puede ser eléctrica");

        Ticket ticket = new Ticket(id, placa, tipo, electrico, ingreso);
        if (estado == EstadoTicket.ACTIVO) {
            if (!salidaTxt.equals("-") || !kwhTxt.equals("-") || !valorTxt.equals("-")) {
                throw new IllegalArgumentException("un ticket ACTIVO debe tener SALIDA, KWH y VALOR en '-' ");
            }
            return ticket;
        }

        LocalDateTime salida = FormatoUtil.parsearFechaHora(salidaTxt);
        BigDecimal kwh = new BigDecimal(kwhTxt.replace(',', '.'));
        BigDecimal valor = new BigDecimal(valorTxt.replace(',', '.'));

        if (estado == EstadoTicket.CERRADO) {
            if (salida.isBefore(ingreso)) throw new IllegalArgumentException("la salida es anterior al ingreso");
            ticket.cerrar(salida, kwh.setScale(1), valor);
        } else {
            if (kwh.compareTo(BigDecimal.ZERO) != 0 || valor.compareTo(BigDecimal.ZERO) != 0) {
                throw new IllegalArgumentException("un ticket ANULADO debe tener KWH=0.0 y VALOR=0");
            }
            ticket.anular(salida);
        }
        return ticket;
    }

    public static int extraerConsecutivo(String texto) {
        Matcher m = TICKET_ID_PATTERN.matcher(texto);
        int max = 0;
        while (m.find()) {
            try { max = Math.max(max, Integer.parseInt(m.group(1))); } catch (NumberFormatException ignored) { }
        }
        return max;
    }

    public synchronized void guardar(List<Ticket> tickets) {
        try {
            Files.createDirectories(ruta.getParent());
            StringBuilder sb = new StringBuilder();
            sb.append(HEADER).append(System.lineSeparator());
            for (Ticket t : tickets) sb.append(formatearTicket(t)).append(System.lineSeparator());
            Path tmp = ruta.resolveSibling(ruta.getFileName().toString() + ".tmp");
            Files.writeString(tmp, sb.toString(), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            Files.move(tmp, ruta, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            erroresRepository.registrar("No se pudo guardar tickets.csv: " + e.getMessage());
            throw new RuntimeException("No se pudo guardar el archivo de tickets: " + e.getMessage(), e);
        }
    }

    private String formatearTicket(Ticket t) {
        String salida = t.getSalida() == null ? "-" : FormatoUtil.formatearFechaHora(t.getSalida());
        String kwh = t.getKwh() == null ? "-" : FormatoUtil.formatearKwh(t.getKwh());
        String valor = t.getValor() == null ? "-" : FormatoUtil.dineroPlano(t.getValor());
        return String.join(";", t.getId(), t.getPlaca(), t.getTipo().name(), t.isElectrico() ? "S" : "N",
                FormatoUtil.formatearFechaHora(t.getIngreso()), salida, kwh, valor, t.getEstado().name());
    }

    public Path getRuta() { return ruta; }
}
