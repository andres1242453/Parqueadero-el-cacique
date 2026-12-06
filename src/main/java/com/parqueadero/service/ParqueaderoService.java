package com.parqueadero.service;

import com.parqueadero.exception.*;
import com.parqueadero.model.*;
import com.parqueadero.repository.ArchivoTicketRepository;
import com.parqueadero.repository.CargaTicketsResult;
import com.parqueadero.repository.ConsecutivoRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ParqueaderoService {
    public static final int CAPACIDAD_CARROS = 40;
    public static final int CAPACIDAD_MOTOS = 25;

    private final ArchivoTicketRepository ticketRepository;
    private final GeneradorTicketService generadorTicketService;
    private final CobroService cobroService = new CobroService();
    private final List<Ticket> tickets;
    private final List<String> advertenciasCarga;

    public ParqueaderoService(ArchivoTicketRepository ticketRepository, ConsecutivoRepository consecutivoRepository) {
        this.ticketRepository = ticketRepository;
        CargaTicketsResult carga = ticketRepository.cargar();
        this.tickets = new ArrayList<>(carga.getTickets());
        this.advertenciasCarga = new ArrayList<>(carga.getAdvertencias());
        this.generadorTicketService = new GeneradorTicketService(consecutivoRepository, carga.getMaxConsecutivoDetectado());
    }

    public synchronized Ticket registrarIngreso(String placaRaw, TipoVehiculo tipo, boolean electrico, LocalDateTime ingreso)
            throws ParqueaderoException {
        if (tipo == null) throw new ParqueaderoException("Debe seleccionar el tipo de vehículo.");
        if (ingreso == null) throw new FechaInvalidaException("Debe ingresar la fecha y hora de ingreso.");

        String placa = com.parqueadero.util.ValidacionUtil.validarPlaca(placaRaw, tipo);
        boolean electricoFinal = (tipo == TipoVehiculo.CAMIONETA) ? false : (electrico && (tipo == TipoVehiculo.CARRO || tipo == TipoVehiculo.MOTO));

        boolean yaDentro = tickets.stream().anyMatch(t -> t.isActivo() && t.getPlaca().equalsIgnoreCase(placa));
        if (yaDentro) throw new VehiculoYaIngresadoException(placa);
        if (!hayCupo(tipo)) throw new CuposAgotadosException(tipo.getNombre());

        Vehiculo vehiculo = crearVehiculo(tipo, placa, electricoFinal, ingreso);
        Ticket ticket = new Ticket(generadorTicketService.generar(), vehiculo.getPlaca(), vehiculo.getTipo(), vehiculo.isElectrico(), vehiculo.getFechaIngreso());
        tickets.add(ticket);
        ticketRepository.guardar(tickets);
        return ticket;
    }

    private Vehiculo crearVehiculo(TipoVehiculo tipo, String placa, boolean electrico, LocalDateTime ingreso) {
        switch (tipo) {
            case CARRO: return new Carro(placa, electrico, ingreso);
            case CAMIONETA: return new Camioneta(placa, ingreso);
            case MOTO: return new Moto(placa, electrico, ingreso);
            default: throw new IllegalArgumentException("Tipo de vehículo no soportado");
        }
    }

    public synchronized DetalleCobro calcularCobro(String placaOTicket, LocalDateTime salida, String kwhTexto) throws ParqueaderoException {
        Ticket ticket = buscarActivoPorPlacaOTicket(placaOTicket).orElseThrow(() -> new VehiculoNoEncontradoException(placaOTicket));
        cobroService.validarSalida(ticket.getIngreso(), salida);
        BigDecimal kwh = cobroService.validarKwh(kwhTexto, ticket.isElectrico(), ticket.getTipo());
        return cobroService.calcular(ticket, salida, kwh);
    }

    public synchronized Ticket confirmarSalida(String placaOTicket, LocalDateTime salida, String kwhTexto) throws ParqueaderoException {
        Ticket ticket = buscarActivoPorPlacaOTicket(placaOTicket).orElseThrow(() -> new VehiculoNoEncontradoException(placaOTicket));
        cobroService.validarSalida(ticket.getIngreso(), salida);
        BigDecimal kwh = cobroService.validarKwh(kwhTexto, ticket.isElectrico(), ticket.getTipo());
        DetalleCobro detalle = cobroService.calcular(ticket, salida, kwh);
        ticket.cerrar(salida, kwh, detalle.getTotal());
        ticketRepository.guardar(tickets);
        return ticket;
    }

    public synchronized Ticket anularTicket(String placaOTicket) throws ParqueaderoException {
        Ticket ticket = buscarPorPlacaOTicket(placaOTicket).orElseThrow(() -> new VehiculoNoEncontradoException(placaOTicket));
        if (ticket.getEstado() == EstadoTicket.ANULADO) throw new TicketNoAnulableException("No se puede anular un ticket que ya fue anulado.");
        if (ticket.getEstado() == EstadoTicket.CERRADO) throw new TicketNoAnulableException("No se puede anular un ticket que ya fue cerrado.");
        ticket.anular(LocalDateTime.now());
        ticketRepository.guardar(tickets);
        return ticket;
    }

    public synchronized Optional<Ticket> buscarActivoPorPlacaOTicket(String valor) {
        if (valor == null) return Optional.empty();
        String v = valor.trim().toUpperCase();
        String placa = com.parqueadero.util.ValidacionUtil.normalizarPlaca(v);
        return tickets.stream().filter(Ticket::isActivo)
                .filter(t -> t.getId().equalsIgnoreCase(v) || t.getPlaca().equalsIgnoreCase(placa))
                .findFirst();
    }

    public synchronized Optional<Ticket> buscarPorPlacaOTicket(String valor) {
        if (valor == null) return Optional.empty();
        String v = valor.trim().toUpperCase();
        String placa = com.parqueadero.util.ValidacionUtil.normalizarPlaca(v);
        Optional<Ticket> activo = tickets.stream().filter(Ticket::isActivo)
                .filter(t -> t.getId().equalsIgnoreCase(v) || t.getPlaca().equalsIgnoreCase(placa))
                .findFirst();
        return activo.isPresent() ? activo : tickets.stream()
                .filter(t -> t.getId().equalsIgnoreCase(v) || t.getPlaca().equalsIgnoreCase(placa))
                .max(Comparator.comparing(Ticket::getIngreso));
    }

    public synchronized List<Ticket> listarActivos() {
        return tickets.stream().filter(Ticket::isActivo).sorted(Comparator.comparing(Ticket::getIngreso).reversed()).collect(Collectors.toList());
    }

    public synchronized List<Ticket> listarTodos() {
        return new ArrayList<>(tickets);
    }

    public synchronized int getCarrosOcupados() {
        return (int) tickets.stream().filter(Ticket::isActivo)
                .filter(t -> t.getTipo() == TipoVehiculo.CARRO || t.getTipo() == TipoVehiculo.CAMIONETA).count();
    }

    public synchronized int getMotosOcupadas() {
        return (int) tickets.stream().filter(Ticket::isActivo).filter(t -> t.getTipo() == TipoVehiculo.MOTO).count();
    }

    public synchronized int getCarrosDisponibles() { return CAPACIDAD_CARROS - getCarrosOcupados(); }
    public synchronized int getMotosDisponibles() { return CAPACIDAD_MOTOS - getMotosOcupadas(); }

    public synchronized boolean hayCupo(TipoVehiculo tipo) {
        return tipo == TipoVehiculo.MOTO ? getMotosOcupadas() < CAPACIDAD_MOTOS : getCarrosOcupados() < CAPACIDAD_CARROS;
    }

    public List<String> getAdvertenciasCarga() { return new ArrayList<>(advertenciasCarga); }
    public CobroService getCobroService() { return cobroService; }
}
