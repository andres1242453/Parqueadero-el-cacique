package com.parqueadero.service;

import com.parqueadero.repository.ConsecutivoRepository;

import java.io.IOException;

public class GeneradorTicketService {
    private final ConsecutivoRepository consecutivoRepository;
    private int ultimo;

    public GeneradorTicketService(ConsecutivoRepository consecutivoRepository, int maxConsecutivoDetectado) {
        this.consecutivoRepository = consecutivoRepository;
        int almacenado = consecutivoRepository.leer();
        this.ultimo = Math.max(almacenado, maxConsecutivoDetectado);

        if (this.ultimo > almacenado) {
            try {
                consecutivoRepository.guardar(this.ultimo);
            } catch (IOException e) {

                System.err.println("No se pudo sincronizar consecutivo: " + e.getMessage());
            }
        }
    }

    public synchronized String generar() {
        ultimo++;
        try {
            consecutivoRepository.guardar(ultimo);
        } catch (IOException e) {

            ultimo--;
            throw new RuntimeException("No se pudo guardar el consecutivo del ticket: " + e.getMessage(), e);
        }
        return formatear(ultimo);
    }

    public static String formatear(int numero) {
        return String.format("T-%04d", numero);
    }

    public synchronized int getUltimo() {
        return ultimo;
    }
}
