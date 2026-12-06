package com.parqueadero.repository;

import com.parqueadero.model.Ticket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CargaTicketsResult {
    private final List<Ticket> tickets;
    private final List<String> advertencias;
    private final int maxConsecutivoDetectado;

    public CargaTicketsResult(List<Ticket> tickets, List<String> advertencias, int maxConsecutivoDetectado) {
        this.tickets = new ArrayList<>(tickets);
        this.advertencias = new ArrayList<>(advertencias);
        this.maxConsecutivoDetectado = maxConsecutivoDetectado;
    }

    public List<Ticket> getTickets() { return Collections.unmodifiableList(tickets); }
    public List<String> getAdvertencias() { return Collections.unmodifiableList(advertencias); }
    public int getMaxConsecutivoDetectado() { return maxConsecutivoDetectado; }
}
