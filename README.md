# Parqueadero El Cacique

Aplicación de escritorio en **JavaFX** para la gestión del parqueadero "El Cacique". Permite registrar ingresos y salidas de vehículos, calcular cobros con reglas de negocio (fracciones, recargo nocturno, máximo por 24h, descuento eléctrico), anular tickets, generar cierres de caja y persistir toda la información en archivos CSV/TXT.

## Objetivo
Automatizar el control de cupos, la liquidación de tarifas y el cierre de caja del parqueadero, aplicando principios de POO y una arquitectura por capas.

## Tecnologías utilizadas
- **Java 17** (compatible con 17+)
- **JavaFX 21** (controls + FXML)
- **Maven** (gestión de dependencias y ejecución)
- **JUnit 5** (pruebas automatizadas)
- Persistencia en **archivos CSV/TXT** (UTF-8)
- `LocalDateTime` para fechas y `BigDecimal` para cálculos monetarios

## Arquitectura del sistema
El proyecto sigue una arquitectura por capas:

- **model**: entidades del dominio (`Vehiculo` abstracto, `Carro`, `Camioneta`, `Moto`, `Ticket`, `DetalleCobro`, `CierreCaja`, enums).
- **interfaces**: contratos (`Calculable`, `Persistible`).
- **repository**: lectura/escritura de archivos (`ArchivoTicketRepository`, `ArchivoErroresRepository`, `CierreRepository`, `ConsecutivoRepository`).
- **service**: lógica de negocio (`ParqueaderoService`, `CobroService`, `CierreCajaService`, `GeneradorTicketService`).
- **controller**: controladores JavaFX (`MainController`).
- **view**: FXML + CSS (`main.fxml`, `styles.css`).
- **util**: utilidades de formato y validación (`FormatoUtil`, `ValidacionUtil`).
- **exception**: excepciones propias del negocio.

## Estructura de carpetas
```
parqueadero-el-cacique/
├── pom.xml
├── README.md
├── datos/
│   ├── tickets.csv
│   ├── errores.log
│   └── consecutivo.txt
└── src/
    ├── main/
    │   ├── java/com/parqueadero/
    │   │   ├── Main.java
    │   │   ├── model/
    │   │   ├── interfaces/
    │   │   ├── repository/
    │   │   ├── service/
    │   │   ├── exception/
    │   │   ├── controller/
    │   │   └── util/
    │   └── resources/
    │       ├── fxml/
    │       └── css/
    └── test/java/com/parqueadero/
```

## Clases principales
- `Vehiculo` (abstracta): base de carro/camioneta/moto; define tarifa y máximo por 24h (polimorfismo).
- `Carro`, `Camioneta`, `Moto`: implementan reglas propias (camioneta nunca eléctrica).
- `Ticket`: registro de ingreso/salida/anulación y estado.
- `DetalleCobro`: resultado detallado del cálculo.
- `CobroService`: calcula fracciones, recargo nocturno, máximos por 24h, descuento eléctrico y energía.
- `ParqueaderoService`: orquesta cupos, ingreso/salida/anulación y persistencia.
- `ArchivoTicketRepository`: persiste `tickets.csv` con el formato exacto y maneja líneas dañadas/encabezado inválido.
- `MainController`: conecta la UI con los servicios.

## POO aplicada
- **Abstracción**: `Vehiculo` define el contrato común de los vehículos.
- **Encapsulamiento**: atributos privados con getters/métodos controlados (`Ticket.cerrar()`, `Ticket.anular()`).
- **Herencia**: `Carro`, `Camioneta`, `Moto` extienden `Vehiculo`.
- **Polimorfismo**: `getTarifaFraccion()` y `getMaximoPor24Horas()` se resuelven según el tipo concreto; `ParqueaderoService` crea el vehículo por tipo.
- **Interfaces**: `Calculable` (contrato de cálculo) y `Persistible<T>` (contrato de persistencia).

## Excepciones propias
`ParqueaderoException` (base), `PlacaInvalidaException`, `VehiculoYaIngresadoException`, `CuposAgotadosException`, `VehiculoNoEncontradoException`, `FechaInvalidaException`, `CargaElectricaInvalidaException`, `TicketNoAnulableException`.  
Se lanzan en la capa de servicio/validación y se capturan en el controlador para mostrar alertas claras sin cerrar la app.

## Persistencia y archivos
Todos en la carpeta `datos/` (UTF-8):

- **`tickets.csv`** (separador `;`, encabezado obligatorio):
  `ID;PLACA;TIPO;ELECTRICO;INGRESO;SALIDA;KWH;VALOR;ESTADO`
  - Fechas: `dd/MM/yyyy HH:mm`. KWh: un decimal con punto. Estados: `ACTIVO|CERRADO|ANULADO`.
  - Activos: `SALIDA;KWH;VALOR` = `-;-;-`. Anulados: fecha de anulación, `0.0`, `0`.
  - Se guarda después de cada operación. Se carga al iniciar.
  - Líneas vacías y comentarios `#` se ignoran (incluso antes del encabezado).
  - Línea dañada: se descarta, se registra en `errores.log` con el número real de línea y se continúa.
  - Encabezado inválido: se renombra el original a `tickets_invalido_AAAAMMddHHmmss.csv`, se informa y se crea uno nuevo.

- **`errores.log`**: `[dd/MM/yyyy HH:mm:ss] mensaje` (acumula historial).

- **`consecutivo.txt`**: último número de ticket usado. Se actualiza de forma atómica (tmp + move) y nunca retrocede. El generador también considera el máximo consecutivo detectado en `tickets.csv` (incluyendo líneas dañadas) para no reutilizar números.

- **`cierre_AAAA-MM-DD.txt`**: cierre por fecha de salida (formato fijo). Los anulados no se incluyen; la energía es informativa y no se suma dos veces al total.

## Reglas de negocio clave
- Cupos: 40 carros/camionetas, 25 motos. Camioneta ocupa cupo de carro.
- Placas: se normalizan (mayúsculas, sin espacios/guiones). Carro/Camioneta `ABC123`, Moto `ABC12D`. Sin `Ñ` ni caracteres especiales.
- Eléctricos: solo carro/moto. Camioneta nunca eléctrica. kWh máx 80, máx 1 decimal, se acepta coma o punto y se guarda con punto.
- Cobro: fracción 15 min. Primeros 10 min gratis; si supera 10 min se cobra desde el ingreso. Toda fracción iniciada se cobra completa.
- Recargo nocturno 20% si la fracción **inicia** entre 22:00 y 05:59.
- Máximo por cada período de 24 horas contado desde el ingreso.
- Descuento eléctrico 50% sobre el parqueo (después de recargos y máximos). La energía no tiene descuento. $900/kWh.
- Redondeo: **una sola vez al final**.

### Decisión documentada (coherencia del caso 3)
El enunciado define "redondeo una sola vez al final" y a la vez muestra para el caso 3 (moto 21:50-22:20) subtotal $1.320 con resultado esperado $1.350. Matemáticamente, 1 fracción diurna ($600) + 1 nocturna ($720) = $1.320, que ya es un valor entero. Para respetar "redondeo una sola vez al final" y cumplir los 4 casos obligatorios, se implementó un **único redondeo final al múltiplo de $50 hacia arriba (CEILING a 50)**. Esto:
- mantiene el caso 1 ($0), caso 2 ($8.400) y caso 4 ($16.650) sin cambios;
- produce $1.350 en el caso 3, tal como lo espera el enunciado.
La decisión queda encapsulada en `CobroService.redondearCincuenta()`.

## Cómo ejecutar el proyecto
Requisitos: JDK 17+ y Maven.

```bash
mvn clean javafx:run
```

Desde un IDE (IntelliJ/Eclipse/VS Code), ejecutar la clase `com.parqueadero.Main` o el goal `javafx:run`.

## Cómo ejecutar las pruebas
```bash
mvn test
```

## Casos de prueba obligatorios (verificados)
1. Carro no eléctrico 07:00-07:10 (10 min) => $0.
2. Carro no eléctrico 07:30-09:10 (100 min) => $8.400.
3. Moto no eléctrica 21:50-22:20 (30 min, 1 fracción nocturna) => $1.350.
4. Carro eléctrico 10:00-12:15, 12,5 kWh => $16.650.

Además se cubren: placas con espacios/guiones, placas inválidas, ingreso duplicado, cupos agotados, camionetas, eléctricos, anulaciones, fechas inválidas, estadías >24h, recargos nocturnos, cierre de caja, líneas dañadas/encabezado inválido y persistencia del consecutivo.

## Notas
- Los cálculos monetarios usan `BigDecimal` (no `double`).
- La interfaz no se bloquea por errores de negocio: se muestran mensajes claros.
- Los datos se guardan tras cada operación y se recuperan al reiniciar.
