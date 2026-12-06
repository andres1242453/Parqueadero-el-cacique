package com.parqueadero.exception;

public class CuposAgotadosException extends ParqueaderoException {
    public CuposAgotadosException(String tipo) {
        super("No hay cupos disponibles para este tipo de vehículo: " + tipo + ".");
    }
}
