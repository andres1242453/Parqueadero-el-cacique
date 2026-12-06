package com.parqueadero.interfaces;

import com.parqueadero.model.DetalleCobro;
import com.parqueadero.model.Ticket;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface Calculable {
    DetalleCobro calcular(Ticket ticket, LocalDateTime salida, BigDecimal kwh);
}
