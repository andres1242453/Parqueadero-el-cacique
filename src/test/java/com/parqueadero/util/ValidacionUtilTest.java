package com.parqueadero.util;

import com.parqueadero.exception.CargaElectricaInvalidaException;
import com.parqueadero.exception.PlacaInvalidaException;
import com.parqueadero.model.TipoVehiculo;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ValidacionUtilTest {

    @Test
    void normalizaPlaca() {
        assertEquals("ABC123", ValidacionUtil.normalizarPlaca(" abc-123 "));
    }

    @Test
    void validaPlacaCarro() throws Exception {
        assertEquals("ABC123", ValidacionUtil.validarPlaca("abc123", TipoVehiculo.CARRO));
    }

    @Test
    void validaPlacaMoto() throws Exception {
        assertEquals("ABC12D", ValidacionUtil.validarPlaca("abc-12d", TipoVehiculo.MOTO));
    }

    @Test
    void rechazaPlacaInvalida() {
        assertThrows(PlacaInvalidaException.class, () -> ValidacionUtil.validarPlaca("AB1234", TipoVehiculo.CARRO));
        assertThrows(PlacaInvalidaException.class, () -> ValidacionUtil.validarPlaca("ABC1234", TipoVehiculo.MOTO));
        assertThrows(PlacaInvalidaException.class, () -> ValidacionUtil.validarPlaca("AÑC123", TipoVehiculo.CARRO));
    }

    @Test
    void validaKwhConComaYPunto() throws Exception {
        assertEquals(new BigDecimal("12.5"), ValidacionUtil.validarKwh("12,5", true, TipoVehiculo.CARRO));
        assertEquals(new BigDecimal("12.5"), ValidacionUtil.validarKwh("12.5", true, TipoVehiculo.MOTO));
    }

    @Test
    void rechazaKwhMayorA80() {
        assertThrows(CargaElectricaInvalidaException.class, () -> ValidacionUtil.validarKwh("80.1", true, TipoVehiculo.CARRO));
    }

    @Test
    void rechazaKwhParaNoElectrico() {
        assertThrows(CargaElectricaInvalidaException.class, () -> ValidacionUtil.validarKwh("10", false, TipoVehiculo.CARRO));
    }

    @Test
    void noElectricoDevuelveCero() throws Exception {
        assertEquals(new BigDecimal("0.0"), ValidacionUtil.validarKwh("", false, TipoVehiculo.CARRO));
    }
}
