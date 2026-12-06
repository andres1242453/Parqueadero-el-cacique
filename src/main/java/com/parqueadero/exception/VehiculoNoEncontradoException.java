package com.parqueadero.exception;

public class VehiculoNoEncontradoException extends ParqueaderoException {
    public VehiculoNoEncontradoException(String placa) {
        super("No se encontró un vehículo activo con la placa o ticket: " + placa + ".");
    }
}
