package com.parqueadero.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class ConsecutivoRepository {
    private final Path ruta;

    public ConsecutivoRepository(Path ruta) {
        this.ruta = ruta;
    }

    public synchronized int leer() {
        try {
            if (!Files.exists(ruta)) return 0;
            String txt = Files.readString(ruta, StandardCharsets.UTF_8).trim();
            if (txt.isEmpty()) return 0;
            return Integer.parseInt(txt);
        } catch (Exception e) {
            return 0;
        }
    }

    public synchronized void guardar(int valor) throws IOException {
        Files.createDirectories(ruta.getParent());
        Path tmp = ruta.resolveSibling(ruta.getFileName().toString() + ".tmp");
        Files.writeString(tmp, String.valueOf(valor), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        Files.move(tmp, ruta, java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
    }
}
