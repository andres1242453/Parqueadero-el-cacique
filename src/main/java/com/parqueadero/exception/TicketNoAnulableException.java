package com.parqueadero.exception;

public class TicketNoAnulableException extends ParqueaderoException {
    public TicketNoAnulableException(String mensaje) {
        super(mensaje);
    }
}
