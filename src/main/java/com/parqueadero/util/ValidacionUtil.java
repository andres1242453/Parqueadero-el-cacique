package com.parqueadero.util;

import com.parqueadero.exception.CargaElectricaInvalidaException;
import com.parqueadero.exception.PlacaInvalidaException;
import com.parqueadero.model.TipoVehiculo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Pattern;

public final class ValidacionUtil {
    private static final Pattern PATRON_CARRO_CAMIONETA = Pattern.compile("^[A-Z]{3}[0-9]{3}$");
    private static final Pattern PATRON_MOTO = Pattern.compile("^[A-Z]{3}[0-9]{2}[A-Z]$");
    private static final Pattern PATRON_KWH = Pattern.compile("^[0-9]+([.,][0-9])?$");
    private static final BigDecimal MAX_KWH = new BigDecimal("80.0");

    private ValidacionUtil() {}


    public static String normalizarPlaca(String placa) {
        if (placa == null) return "";
        return placa.toUpperCase().replace(" ", "").replace("-", "").trim();
    }


    public static String validarPlaca(String placaRaw, TipoVehiculo tipo) throws PlacaInvalidaException {
        String placa = normalizarPlaca(placaRaw);
        if (placa.isEmpty() || placa.contains("Ñ") || !placa.matches("[A-Z0-9]+")) {
            throw new PlacaInvalidaException(placaRaw);
        }
        boolean valido;
        if (tipo == TipoVehiculo.MOTO) {
            valido = PATRON_MOTO.matcher(placa).matches();
        } else {

            valido = PATRON_CARRO_CAMIONETA.matcher(placa).matches();
        }
        if (!valido) {
            throw new PlacaInvalidaException(placaRaw);
        }
        return placa;
    }


    public static BigDecimal validarKwh(String entrada, boolean electrico, TipoVehiculo tipo) throws CargaElectricaInvalidaException {
        if (!electrico) {

            if (entrada != null && !entrada.trim().isEmpty()) {
                String normal = entrada.trim().replace(',', '.');
                if (!normal.equals("0") && !normal.equals("0.0")) {
                    throw new CargaElectricaInvalidaException("Solo los vehículos eléctricos pueden registrar consumo de energía.");
                }
            }
            return BigDecimal.ZERO.setScale(1);
        }
        if (tipo == TipoVehiculo.CAMIONETA) {
            throw new CargaElectricaInvalidaException("Las camionetas no pueden registrar carga eléctrica.");
        }
        if (entrada == null || entrada.trim().isEmpty()) {
            throw new CargaElectricaInvalidaException("Debe ingresar el consumo en kWh para un vehículo eléctrico.");
        }
        String normal = entrada.trim().replace(',', '.');
        if (!PATRON_KWH.matcher(normal).matches()) {
            throw new CargaElectricaInvalidaException("El consumo eléctrico debe tener máximo un decimal. Ejemplo: 12,5");
        }
        BigDecimal valor = new BigDecimal(normal).setScale(1, RoundingMode.UNNECESSARY);
        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new CargaElectricaInvalidaException("El consumo eléctrico no puede ser negativo.");
        }
        if (valor.compareTo(MAX_KWH) > 0) {
            throw new CargaElectricaInvalidaException("El consumo eléctrico supera los 80 kWh permitidos.");
        }
        return valor;
    }
}
