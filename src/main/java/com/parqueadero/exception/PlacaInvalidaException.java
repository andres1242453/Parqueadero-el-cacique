package com.parqueadero.exception;

public class PlacaInvalidaException extends ParqueaderoException {
    public PlacaInvalidaException(String placa) {
        super("La placa ingresada no tiene un formato válido: " + placa
                + ". Carro/Camioneta: 3 letras y 3 números (ABC123). Moto: 3 letras, 2 números y 1 letra (ABC12D).");
    }
}
