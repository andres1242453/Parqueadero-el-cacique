package com.parqueadero.model;

public enum TipoVehiculo {
    CARRO("Carro", 1200, 25000),
    CAMIONETA("Camioneta", 1500, 30000),
    MOTO("Moto", 600, 10000);

    private final String nombre;
    private final int tarifaFraccion;
    private final int maximo24Horas;

    TipoVehiculo(String nombre, int tarifaFraccion, int maximo24Horas) {
        this.nombre = nombre;
        this.tarifaFraccion = tarifaFraccion;
        this.maximo24Horas = maximo24Horas;
    }

    public String getNombre() {
        return nombre;
    }

    public int getTarifaFraccion() {
        return tarifaFraccion;
    }

    public int getMaximo24Horas() {
        return maximo24Horas;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
