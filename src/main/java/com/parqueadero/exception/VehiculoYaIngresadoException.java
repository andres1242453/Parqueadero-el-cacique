package com.parqueadero.exception;

public class VehiculoYaIngresadoException extends ParqueaderoException {
    public VehiculoYaIngresadoException(String placa) {
        super("Este vehículo ya se encuentra dentro del parqueadero. Placa: " + placa + ".");
    }
}
