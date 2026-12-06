package com.parqueadero.repository;

import com.parqueadero.interfaces.Persistible;
import com.parqueadero.model.CierreCaja;
import com.parqueadero.util.FormatoUtil;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class CierreRepository {
    private final Path directorio;

    public CierreRepository(Path directorio) {
        this.directorio = directorio;
    }

    public Path rutaParaFecha(String fechaIso) {
        return directorio.resolve("cierre_" + fechaIso + ".txt");
    }

    public synchronized Path guardar(CierreCaja cierre, String fechaIso) throws IOException {
        Files.createDirectories(directorio);
        Path ruta = rutaParaFecha(fechaIso);
        StringBuilder sb = new StringBuilder();
        sb.append("CIERRE;").append(cierre.getFecha()).append(System.lineSeparator());
        sb.append("CARRO;").append(cierre.getCarrosCantidad()).append(";").append(FormatoUtil.dineroPlano(cierre.getCarrosValor())).append(System.lineSeparator());
        sb.append("CAMIONETA;").append(cierre.getCamionetasCantidad()).append(";").append(FormatoUtil.dineroPlano(cierre.getCamionetasValor())).append(System.lineSeparator());
        sb.append("MOTO;").append(cierre.getMotosCantidad()).append(";").append(FormatoUtil.dineroPlano(cierre.getMotosValor())).append(System.lineSeparator());
        sb.append("ENERGIA;").append(FormatoUtil.formatearKwh(cierre.getEnergiaKwh())).append(";").append(FormatoUtil.dineroPlano(cierre.getEnergiaValor())).append(System.lineSeparator());
        sb.append("TOTAL;").append(cierre.getTotalCantidad()).append(";").append(FormatoUtil.dineroPlano(cierre.getTotalValor())).append(System.lineSeparator());
        Files.writeString(ruta, sb.toString(), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        return ruta;
    }
}
