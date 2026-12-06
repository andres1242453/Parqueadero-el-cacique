package com.parqueadero.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.List;

import com.parqueadero.util.FormatoUtil;

public class ArchivoErroresRepository {
    private final Path ruta;

    public ArchivoErroresRepository(Path ruta) {
        this.ruta = ruta;
    }

    public synchronized void registrar(String mensaje) {
        try {
            Files.createDirectories(ruta.getParent());
            String linea = "[" + LocalDateTime.now().format(FormatoUtil.FECHA_HORA_LOG) + "] " + mensaje + System.lineSeparator();
            Files.writeString(ruta, linea, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {

            System.err.println("No se pudo escribir en errores.log: " + e.getMessage());
        }
    }

    public Path getRuta() {
        return ruta;
    }
}
