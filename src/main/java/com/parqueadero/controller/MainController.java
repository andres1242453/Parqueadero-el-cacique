package com.parqueadero.controller;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Duration;
import com.parqueadero.exception.ParqueaderoException;
import com.parqueadero.model.*;
import com.parqueadero.repository.ArchivoErroresRepository;
import com.parqueadero.repository.ArchivoTicketRepository;
import com.parqueadero.repository.CierreRepository;
import com.parqueadero.repository.ConsecutivoRepository;
import com.parqueadero.service.CierreCajaService;
import com.parqueadero.service.ParqueaderoService;
import com.parqueadero.util.FormatoUtil;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Optional;

public class MainController {


    @FXML private Label lblCarrosTotal;
    @FXML private Label lblCarrosOcupados;
    @FXML private Label lblCarrosDisponibles;
    @FXML private Label lblMotosTotal;
    @FXML private Label lblMotosOcupadas;
    @FXML private Label lblMotosDisponibles;
    @FXML private Label lblTotalDentro;


    @FXML private TextField txtPlacaEntrada;
    @FXML private ComboBox<TipoVehiculo> cmbTipoEntrada;
    @FXML private CheckBox chkElectrico;
    @FXML private TextField txtFechaEntrada;
    @FXML private CheckBox chkHoraActualEntrada;
    @FXML private Label lblMensajeEntrada;


    @FXML private TextField txtBuscarSalida;
    @FXML private Label lblSalidaTicket;
    @FXML private Label lblSalidaTipo;
    @FXML private Label lblSalidaIngreso;
    @FXML private Label lblSalidaEstado;
    @FXML private TextField txtFechaSalida;
    @FXML private CheckBox chkHoraActualSalida;
    @FXML private TextField txtKwh;
    @FXML private Label lblMensajeSalida;
    @FXML private TextArea txtDetalleCobro;
    @FXML private Button btnConfirmarSalida;


    @FXML private TextField txtBuscarAnular;
    @FXML private Label lblAnularInfo;
    @FXML private Label lblMensajeAnular;


    @FXML private TableView<TicketRow> tablaActivos;
    @FXML private TableColumn<TicketRow, String> colTicket;
    @FXML private TableColumn<TicketRow, String> colPlaca;
    @FXML private TableColumn<TicketRow, String> colTipo;
    @FXML private TableColumn<TicketRow, String> colElectrico;
    @FXML private TableColumn<TicketRow, String> colIngreso;
    @FXML private TableColumn<TicketRow, String> colTiempo;
    @FXML private TableColumn<TicketRow, String> colCupo;


    @FXML private DatePicker dpCierre;
    @FXML private Label lblCierreCarros;
    @FXML private Label lblCierreCamionetas;
    @FXML private Label lblCierreMotos;
    @FXML private Label lblCierreEnergia;
    @FXML private Label lblCierreTotal;
    @FXML private Label lblMensajeCierre;

    private ParqueaderoService parqueaderoService;
    private CierreCajaService cierreCajaService;
    private Ticket ticketSalidaActual;
    private DetalleCobro detalleActual;
    private LocalDateTime salidaCalculada;
    private final ObservableList<TicketRow> datosTabla = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        Path base = Path.of("datos");
        ArchivoErroresRepository erroresRepo = new ArchivoErroresRepository(base.resolve("errores.log"));
        ArchivoTicketRepository ticketRepo = new ArchivoTicketRepository(base.resolve("tickets.csv"), erroresRepo);
        ConsecutivoRepository consecutivoRepo = new ConsecutivoRepository(base.resolve("consecutivo.txt"));
        CierreRepository cierreRepo = new CierreRepository(base);

        this.parqueaderoService = new ParqueaderoService(ticketRepo, consecutivoRepo);
        this.cierreCajaService = new CierreCajaService(cierreRepo);

        configurarFormularioEntrada();
        configurarTabla();
        configurarCierre();

        refrescarTodo();
        mostrarAdvertenciasCarga();


        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(30), e -> refrescarTabla()));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void configurarFormularioEntrada() {
        cmbTipoEntrada.setItems(FXCollections.observableArrayList(TipoVehiculo.values()));
        cmbTipoEntrada.getSelectionModel().select(TipoVehiculo.CARRO);
        cmbTipoEntrada.valueProperty().addListener((obs, old, val) -> {
            boolean esCamioneta = val == TipoVehiculo.CAMIONETA;
            if (esCamioneta) {
                chkElectrico.setSelected(false);
                chkElectrico.setDisable(true);
            } else {
                chkElectrico.setDisable(false);
            }
        });
        chkHoraActualEntrada.setSelected(true);
        txtFechaEntrada.setDisable(true);
        chkHoraActualEntrada.selectedProperty().addListener((obs, o, usarActual) -> {
            txtFechaEntrada.setDisable(usarActual);
            if (!usarActual && (txtFechaEntrada.getText() == null || txtFechaEntrada.getText().isBlank())) {
                txtFechaEntrada.setText(LocalDateTime.now().format(FormatoUtil.FECHA_HORA));
            }
        });
    }

    private void configurarTabla() {
        colTicket.setCellValueFactory(new PropertyValueFactory<>("ticket"));
        colPlaca.setCellValueFactory(new PropertyValueFactory<>("placa"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colElectrico.setCellValueFactory(new PropertyValueFactory<>("electrico"));
        colIngreso.setCellValueFactory(new PropertyValueFactory<>("ingreso"));
        colTiempo.setCellValueFactory(new PropertyValueFactory<>("tiempo"));
        colCupo.setCellValueFactory(new PropertyValueFactory<>("cupo"));
        tablaActivos.setItems(datosTabla);
        tablaActivos.setPlaceholder(new Label("No hay vehículos dentro del parqueadero."));
    }

    private void configurarCierre() {
        dpCierre.setValue(LocalDate.now());
        chkHoraActualSalida.setSelected(true);
        txtFechaSalida.setDisable(true);
        chkHoraActualSalida.selectedProperty().addListener((obs, o, usarActual) -> {
            txtFechaSalida.setDisable(usarActual);
            if (!usarActual && (txtFechaSalida.getText() == null || txtFechaSalida.getText().isBlank())) {
                txtFechaSalida.setText(LocalDateTime.now().format(FormatoUtil.FECHA_HORA));
            }
        });
        btnConfirmarSalida.setDisable(true);
    }

    private void mostrarAdvertenciasCarga() {
        if (!parqueaderoService.getAdvertenciasCarga().isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (String a : parqueaderoService.getAdvertenciasCarga()) {
                sb.append("- ").append(a).append("\n");
            }
            mostrarAlerta(Alert.AlertType.WARNING, "Advertencias al cargar datos",
                    "Se encontraron novedades al leer los archivos de datos.", sb.toString());
        }
    }



    @FXML
    public void onRegistrarEntrada() {
        try {
            String placa = txtPlacaEntrada.getText();
            TipoVehiculo tipo = cmbTipoEntrada.getValue();
            boolean electrico = chkElectrico.isSelected();
            LocalDateTime ingreso = chkHoraActualEntrada.isSelected() ? LocalDateTime.now() : parsearFechaHora(txtFechaEntrada.getText(), "ingreso");

            Ticket ticket = parqueaderoService.registrarIngreso(placa, tipo, electrico, ingreso);
            lblMensajeEntrada.setStyle("-fx-text-fill: #1f8f4e;");
            lblMensajeEntrada.setText("Entrada registrada. Ticket generado: " + ticket.getId());
            txtPlacaEntrada.clear();
            chkElectrico.setSelected(false);
            if (!chkHoraActualEntrada.isSelected()) {
                txtFechaEntrada.setText(LocalDateTime.now().format(FormatoUtil.FECHA_HORA));
            }
            refrescarTodo();
        } catch (ParqueaderoException e) {
            lblMensajeEntrada.setStyle("-fx-text-fill: #c0392b;");
            lblMensajeEntrada.setText(e.getMessage());
        } catch (DateTimeParseException e) {
            lblMensajeEntrada.setStyle("-fx-text-fill: #c0392b;");
            lblMensajeEntrada.setText("La fecha de ingreso no es válida. Use el formato dd/MM/yyyy HH:mm.");
        } catch (Exception e) {
            lblMensajeEntrada.setStyle("-fx-text-fill: #c0392b;");
            lblMensajeEntrada.setText("Ocurrió un error al registrar la entrada: " + e.getMessage());
        }
    }

    @FXML
    public void onLimpiarEntrada() {
        txtPlacaEntrada.clear();
        cmbTipoEntrada.getSelectionModel().select(TipoVehiculo.CARRO);
        chkElectrico.setSelected(false);
        chkHoraActualEntrada.setSelected(true);
        lblMensajeEntrada.setText("");
    }



    @FXML
    public void onBuscarSalida() {
        try {
            String criterio = txtBuscarSalida.getText();
            Optional<Ticket> opt = parqueaderoService.buscarActivoPorPlacaOTicket(criterio);
            if (!opt.isPresent()) {
                limpiarDetalleSalida();
                lblMensajeSalida.setStyle("-fx-text-fill: #c0392b;");
                lblMensajeSalida.setText("No se encontró un vehículo activo con esa placa o ticket.");
                return;
            }
            ticketSalidaActual = opt.get();
            lblSalidaTicket.setText(ticketSalidaActual.getId());
            lblSalidaTipo.setText(ticketSalidaActual.getTipo().getNombre() + (ticketSalidaActual.isElectrico() ? " (Eléctrico)" : ""));
            lblSalidaIngreso.setText(FormatoUtil.formatearFechaHora(ticketSalidaActual.getIngreso()));
            lblSalidaEstado.setText(ticketSalidaActual.getEstado().name());
            txtKwh.setDisable(!ticketSalidaActual.isElectrico());
            if (!ticketSalidaActual.isElectrico()) {
                txtKwh.clear();
            }
            lblMensajeSalida.setStyle("-fx-text-fill: #2c3e50;");
            lblMensajeSalida.setText("Vehículo encontrado. Ingrese la salida y calcule el cobro.");
            txtDetalleCobro.clear();
            btnConfirmarSalida.setDisable(true);
            detalleActual = null;
        } catch (Exception e) {
            lblMensajeSalida.setStyle("-fx-text-fill: #c0392b;");
            lblMensajeSalida.setText("Error al buscar: " + e.getMessage());
        }
    }

    @FXML
    public void onCalcularCobro() {
        if (ticketSalidaActual == null) {
            lblMensajeSalida.setStyle("-fx-text-fill: #c0392b;");
            lblMensajeSalida.setText("Primero busque un vehículo activo.");
            return;
        }
        try {
            LocalDateTime salida = chkHoraActualSalida.isSelected() ? LocalDateTime.now() : parsearFechaHora(txtFechaSalida.getText(), "salida");
            salidaCalculada = salida;
            detalleActual = parqueaderoService.calcularCobro(ticketSalidaActual.getId(), salida, txtKwh.getText());
            txtDetalleCobro.setText(construirDetalle(detalleActual, salidaCalculada));
            btnConfirmarSalida.setDisable(false);
            lblMensajeSalida.setStyle("-fx-text-fill: #1f8f4e;");
            lblMensajeSalida.setText("Cobro calculado. Revise el detalle y confirme la salida.");
        } catch (ParqueaderoException e) {
            btnConfirmarSalida.setDisable(true);
            detalleActual = null;
            txtDetalleCobro.clear();
            lblMensajeSalida.setStyle("-fx-text-fill: #c0392b;");
            lblMensajeSalida.setText(e.getMessage());
        } catch (DateTimeParseException e) {
            lblMensajeSalida.setStyle("-fx-text-fill: #c0392b;");
            lblMensajeSalida.setText("La fecha de salida no es válida. Use el formato dd/MM/yyyy HH:mm.");
        } catch (Exception e) {
            lblMensajeSalida.setStyle("-fx-text-fill: #c0392b;");
            lblMensajeSalida.setText("Error al calcular: " + e.getMessage());
        }
    }

    @FXML
    public void onConfirmarSalida() {
        if (ticketSalidaActual == null || detalleActual == null) {
            lblMensajeSalida.setStyle("-fx-text-fill: #c0392b;");
            lblMensajeSalida.setText("Debe calcular el cobro antes de confirmar la salida.");
            return;
        }
        try {
            LocalDateTime salida = chkHoraActualSalida.isSelected() ? LocalDateTime.now() : parsearFechaHora(txtFechaSalida.getText(), "salida");
            Ticket cerrado = parqueaderoService.confirmarSalida(ticketSalidaActual.getId(), salida, txtKwh.getText());
            lblMensajeSalida.setStyle("-fx-text-fill: #1f8f4e;");
            lblMensajeSalida.setText("Salida registrada correctamente. Total cobrado: " + FormatoUtil.formatearDinero(cerrado.getValor()));
            limpiarDetalleSalida();
            txtBuscarSalida.clear();
            txtKwh.clear();
            refrescarTodo();
        } catch (ParqueaderoException e) {
            lblMensajeSalida.setStyle("-fx-text-fill: #c0392b;");
            lblMensajeSalida.setText(e.getMessage());
        } catch (DateTimeParseException e) {
            lblMensajeSalida.setStyle("-fx-text-fill: #c0392b;");
            lblMensajeSalida.setText("La fecha de salida no es válida. Use el formato dd/MM/yyyy HH:mm.");
        } catch (Exception e) {
            lblMensajeSalida.setStyle("-fx-text-fill: #c0392b;");
            lblMensajeSalida.setText("Error al confirmar la salida: " + e.getMessage());
        }
    }

    private void limpiarDetalleSalida() {
        ticketSalidaActual = null;
        detalleActual = null;
        salidaCalculada = null;
        lblSalidaTicket.setText("-");
        lblSalidaTipo.setText("-");
        lblSalidaIngreso.setText("-");
        lblSalidaEstado.setText("-");
        txtDetalleCobro.clear();
        btnConfirmarSalida.setDisable(true);
        txtKwh.setDisable(false);
    }

    private String construirDetalle(DetalleCobro d, LocalDateTime salida) {
        Ticket t = d.getTicket();
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("        DETALLE DE COBRO\n");
        sb.append("========================================\n");
        sb.append("Placa:                 ").append(t.getPlaca()).append("\n");
        sb.append("Tipo de vehículo:      ").append(t.getTipo().getNombre()).append("\n");
        sb.append("Número de ticket:      ").append(t.getId()).append("\n");
        sb.append("Fecha/hora ingreso:    ").append(FormatoUtil.formatearFechaHora(t.getIngreso())).append("\n");
        sb.append("Fecha/hora salida:     ").append(FormatoUtil.formatearFechaHora(salida)).append("\n");
        sb.append("Tiempo total:          ").append(d.getTiempoFormateado()).append(" (" + d.getMinutosTotales() + " min)\n");
        sb.append("Fracciones cobradas:   ").append(d.getFracciones()).append("\n");
        sb.append("Fracciones nocturnas:  ").append(d.getFraccionesNocturnas()).append("\n");
        sb.append("----------------------------------------\n");
        sb.append("Valor parqueo:         ").append(FormatoUtil.formatearDinero(d.getValorParqueo())).append("\n");
        sb.append("Descuento eléctrico:   ").append(FormatoUtil.formatearDinero(d.getDescuentoElectrico())).append("\n");
        sb.append("Consumo energía (kWh): ").append(FormatoUtil.formatearKwh(t.getKwh())).append("\n");
        sb.append("Valor energía:         ").append(FormatoUtil.formatearDinero(d.getValorEnergia())).append("\n");
        sb.append("----------------------------------------\n");
        sb.append("Subtotal:              ").append(FormatoUtil.formatearDinero(d.getSubtotal())).append("\n");
        sb.append("TOTAL A PAGAR:         ").append(FormatoUtil.formatearDinero(d.getTotal())).append("\n");
        sb.append("========================================\n");
        return sb.toString();
    }



    @FXML
    public void onBuscarAnular() {
        String criterio = txtBuscarAnular.getText();
        Optional<Ticket> opt = parqueaderoService.buscarPorPlacaOTicket(criterio);
        if (!opt.isPresent()) {
            lblAnularInfo.setText("No se encontró un ticket con esa placa o número.");
            lblMensajeAnular.setText("");
            return;
        }
        Ticket t = opt.get();
        lblAnularInfo.setText("Ticket: " + t.getId() + " | Placa: " + t.getPlaca() + " | Tipo: " + t.getTipo().getNombre()
                + " | Ingreso: " + FormatoUtil.formatearFechaHora(t.getIngreso()) + " | Estado: " + t.getEstado());
        lblMensajeAnular.setStyle("-fx-text-fill: #2c3e50;");
        lblMensajeAnular.setText(t.isActivo() ? "Ticket activo listo para anular." : "Este ticket no se puede anular (estado: " + t.getEstado() + ").");
    }

    @FXML
    public void onAnularTicket() {
        String criterio = txtBuscarAnular.getText();
        Optional<Ticket> opt = parqueaderoService.buscarPorPlacaOTicket(criterio);
        if (!opt.isPresent()) {
            lblMensajeAnular.setStyle("-fx-text-fill: #c0392b;");
            lblMensajeAnular.setText("No se encontró un ticket con esa placa o número.");
            return;
        }
        Ticket t = opt.get();
        if (!t.isActivo()) {
            lblMensajeAnular.setStyle("-fx-text-fill: #c0392b;");
            lblMensajeAnular.setText("No se puede anular un ticket que ya fue cerrado o anulado.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar anulación");
        confirm.setHeaderText("¿Anular el ticket " + t.getId() + "?");
        confirm.setContentText("Placa: " + t.getPlaca() + "\nEsta acción liberará el cupo y no generará cobro.");
        Optional<ButtonType> res = confirm.showAndWait();
        if (!res.isPresent() || res.get() != ButtonType.OK) {
            return;
        }

        try {
            parqueaderoService.anularTicket(t.getId());
            lblMensajeAnular.setStyle("-fx-text-fill: #1f8f4e;");
            lblMensajeAnular.setText("Ticket " + t.getId() + " anulado correctamente. El cupo fue liberado.");
            lblAnularInfo.setText("");
            txtBuscarAnular.clear();
            refrescarTodo();
        } catch (ParqueaderoException e) {
            lblMensajeAnular.setStyle("-fx-text-fill: #c0392b;");
            lblMensajeAnular.setText(e.getMessage());
        }
    }



    @FXML
    public void onGenerarCierre() {
        LocalDate fecha = dpCierre.getValue();
        if (fecha == null) {
            lblMensajeCierre.setStyle("-fx-text-fill: #c0392b;");
            lblMensajeCierre.setText("Seleccione una fecha para generar el cierre.");
            return;
        }
        try {
            CierreCaja cierre = cierreCajaService.calcularCierre(fecha, parqueaderoService.listarTodos());
            Path ruta = cierreCajaService.generarArchivo(cierre, fecha);
            lblCierreCarros.setText(cierre.getCarrosCantidad() + " | " + FormatoUtil.formatearDinero(cierre.getCarrosValor()));
            lblCierreCamionetas.setText(cierre.getCamionetasCantidad() + " | " + FormatoUtil.formatearDinero(cierre.getCamionetasValor()));
            lblCierreMotos.setText(cierre.getMotosCantidad() + " | " + FormatoUtil.formatearDinero(cierre.getMotosValor()));
            lblCierreEnergia.setText(FormatoUtil.formatearKwh(cierre.getEnergiaKwh()) + " kWh | " + FormatoUtil.formatearDinero(cierre.getEnergiaValor()));
            lblCierreTotal.setText(cierre.getTotalCantidad() + " | " + FormatoUtil.formatearDinero(cierre.getTotalValor()));
            lblMensajeCierre.setStyle("-fx-text-fill: #1f8f4e;");
            lblMensajeCierre.setText("Cierre generado correctamente en: " + ruta.toAbsolutePath());
        } catch (Exception e) {
            lblMensajeCierre.setStyle("-fx-text-fill: #c0392b;");
            lblMensajeCierre.setText("No se pudo generar el cierre: " + e.getMessage());
        }
    }



    @FXML
    public void onActualizarTabla() {
        refrescarTodo();
    }

    private void refrescarTodo() {
        refrescarDashboard();
        refrescarTabla();
    }

    private void refrescarDashboard() {
        lblCarrosTotal.setText(String.valueOf(ParqueaderoService.CAPACIDAD_CARROS));
        lblCarrosOcupados.setText(String.valueOf(parqueaderoService.getCarrosOcupados()));
        lblCarrosDisponibles.setText(String.valueOf(parqueaderoService.getCarrosDisponibles()));
        lblMotosTotal.setText(String.valueOf(ParqueaderoService.CAPACIDAD_MOTOS));
        lblMotosOcupadas.setText(String.valueOf(parqueaderoService.getMotosOcupadas()));
        lblMotosDisponibles.setText(String.valueOf(parqueaderoService.getMotosDisponibles()));
        int totalDentro = parqueaderoService.getCarrosOcupados() + parqueaderoService.getMotosOcupadas();
        lblTotalDentro.setText(String.valueOf(totalDentro));
    }

    private void refrescarTabla() {
        datosTabla.clear();
        LocalDateTime ahora = LocalDateTime.now();
        for (Ticket t : parqueaderoService.listarActivos()) {
            datosTabla.add(new TicketRow(t, ahora));
        }
    }

    private LocalDateTime parsearFechaHora(String texto, String campo) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new DateTimeParseException("vacío", texto == null ? "" : texto, 0);
        }
        return FormatoUtil.parsearFechaHora(texto.trim());
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String header, String contenido) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(header);
        alert.setContentText(contenido);
        alert.getDialogPane().setMinWidth(520);
        alert.showAndWait();
    }


    public static class TicketRow {
        private final String ticket;
        private final String placa;
        private final String tipo;
        private final String electrico;
        private final String ingreso;
        private final String tiempo;
        private final String cupo;

        public TicketRow(Ticket t, LocalDateTime ahora) {
            this.ticket = t.getId();
            this.placa = t.getPlaca();
            this.tipo = t.getTipo().getNombre();
            this.electrico = t.isElectrico() ? "Sí" : "No";
            this.ingreso = FormatoUtil.formatearFechaHora(t.getIngreso());
            java.time.Duration d = java.time.Duration.between(t.getIngreso(), ahora);
            long mins = Math.max(0, d.toMinutes());
            this.tiempo = (mins / 60) + "h " + (mins % 60) + "m";
            this.cupo = (t.getTipo() == TipoVehiculo.MOTO) ? "Moto" : "Carro";
        }

        public String getTicket() { return ticket; }
        public String getPlaca() { return placa; }
        public String getTipo() { return tipo; }
        public String getElectrico() { return electrico; }
        public String getIngreso() { return ingreso; }
        public String getTiempo() { return tiempo; }
        public String getCupo() { return cupo; }
    }
}
