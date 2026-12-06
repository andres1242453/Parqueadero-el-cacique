package com.parqueadero.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class FormatoUtil {
    public static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    public static final DateTimeFormatter FECHA_ARCHIVO = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter FECHA_HORA_ARCHIVO = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    public static final DateTimeFormatter FECHA_HORA_LOG = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private FormatoUtil() {}

    public static String formatearFechaHora(LocalDateTime fechaHora) {
        return fechaHora == null ? "-" : fechaHora.format(FECHA_HORA);
    }

    public static LocalDateTime parsearFechaHora(String texto) {
        return LocalDateTime.parse(texto.trim(), FECHA_HORA);
    }

    public static String formatearKwh(BigDecimal kwh) {
        if (kwh == null) return "0.0";
        return kwh.setScale(1, RoundingMode.HALF_UP).toPlainString();
    }

    public static String formatearDinero(BigDecimal valor) {
        if (valor == null) return "$0";
        BigDecimal v = valor.setScale(0, RoundingMode.HALF_UP);
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(new Locale("es", "CO"));
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        DecimalFormat df = new DecimalFormat("$#,##0", symbols);
        return df.format(v);
    }

    public static String dineroPlano(BigDecimal valor) {
        if (valor == null) return "0";
        return valor.setScale(0, RoundingMode.HALF_UP).toPlainString();
    }
}
