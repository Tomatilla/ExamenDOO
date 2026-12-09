package cl.duoc.examen.controller;

import cl.duoc.examen.Launcher;
import cl.duoc.examen.dao.FotoLumenDAO;
import cl.duoc.examen.dao.MySQLFotoLumenDAO;
import cl.duoc.examen.model.Cliente;
import cl.duoc.examen.model.Producto;
import cl.duoc.examen.model.ReservaFoto;
import cl.duoc.examen.model.Retrato;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;
import javafx.util.StringConverter;

import java.util.List;
import java.util.Optional;

/**
 * Controlador de la pantalla principal
 * Se comunica directamente con el dao, sin utilizar repository
 * Favor de no volver a cambiar el nombre del dao/DAO
 */
public class FotoLumenController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<ReservaFoto> tablaReservas;
    @FXML private TableColumn<ReservaFoto, String> colCodigo;
    @FXML private TableColumn<ReservaFoto, String> colTipo;
    @FXML private TableColumn<ReservaFoto, String> colCliente;
    @FXML private TableColumn<ReservaFoto, String> colEstado;
    @FXML private TableColumn<ReservaFoto, Integer> colValor;
    @FXML private Button btnRegistrar;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Label lblCantidad;

    private final FotoLumenDAO dao = new MySQLFotoLumenDAO();
    private final ObservableList<ReservaFoto> reservas = FXCollections.observableArrayList();
    private FilteredList<ReservaFoto> reservasFiltradas;

    @FXML
    public void initialize() {
        configurarTabla();
        configurarBusqueda();
        configurarBotones();
        cargarReservas();
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(dato ->
                new javafx.beans.property.ReadOnlyStringWrapper(dato.getValue().getCodigo()));
        colTipo.setCellValueFactory(dato ->
                new javafx.beans.property.ReadOnlyStringWrapper(dato.getValue().getTipo()));
        colCliente.setCellValueFactory(dato ->
                new javafx.beans.property.ReadOnlyStringWrapper(dato.getValue().getCliente().getNombre()));
        colEstado.setCellValueFactory(dato ->
                new javafx.beans.property.ReadOnlyStringWrapper(dato.getValue().getEstado()));
        colValor.setCellValueFactory(dato ->
                new javafx.beans.property.ReadOnlyObjectWrapper<>(dato.getValue().calcularValor()));
        colValor.setCellFactory(columna -> new TableCell<ReservaFoto, Integer>() {
            @Override
            protected void updateItem(Integer valor, boolean vacio) {
                super.updateItem(valor, vacio);
                setText(vacio || valor == null ? null : "$" + String.format("%,d", valor));
            }
        });

        // I2: cada estado se muestra con un color de fila diferente.
        tablaReservas.setRowFactory(tv -> new TableRow<ReservaFoto>() {
            @Override
            protected void updateItem(ReservaFoto reserva, boolean vacio) {
                super.updateItem(reserva, vacio);
                if (vacio || reserva == null) {
                    setStyle("");
                } else if (ReservaFoto.PENDIENTE.equals(reserva.getEstado())) {
                    setStyle("-fx-background-color: #fff3cd;");
                } else if (ReservaFoto.EN_PROCESO.equals(reserva.getEstado())) {
                    setStyle("-fx-background-color: #dceeff;");
                } else if (ReservaFoto.FINALIZADA.equals(reserva.getEstado())) {
                    setStyle("-fx-background-color: #dff3e4;");
                } else {
                    setStyle("");
                }
            }
        });
    }

    private void configurarBusqueda() {
        reservasFiltradas = new FilteredList<>(reservas, reserva -> true);
        tablaReservas.setItems(reservasFiltradas);
        txtBuscar.textProperty().addListener((observable, anterior, nuevo) -> {
            String texto = nuevo == null ? "" : nuevo.trim().toLowerCase();
            reservasFiltradas.setPredicate(reserva -> texto.isEmpty()
                    || reserva.getCodigo().toLowerCase().contains(texto)
                    || reserva.getCliente().getNombre().toLowerCase().contains(texto));
            actualizarCantidad();
        });
    }

    private void configurarBotones() {
        btnEditar.disableProperty().bind(tablaReservas.getSelectionModel().selectedItemProperty().isNull());
        btnEliminar.disableProperty().bind(tablaReservas.getSelectionModel().selectedItemProperty().isNull());
    }

    private void cargarReservas() {
        try {
            List<ReservaFoto> datos = dao.listarReservas();
            reservas.setAll(datos);
            actualizarCantidad();
        } catch (RuntimeException e) {
            mostrarError("No se pudieron cargar las solicitudes", e.getMessage());
        }
    }

    private void actualizarCantidad() {
        if (lblCantidad != null) {
            lblCantidad.setText("Solicitudes: " + (reservasFiltradas == null
                    ? reservas.size() : reservasFiltradas.size()));
        }
    }

    @FXML
    private void registrarReserva() {
        try {
            Optional<ReservaFoto> resultado = mostrarFormulario(null);
            resultado.ifPresent(reserva -> {
                try {
                    validarLimiteR2(reserva, null);
                    if (!existeClienteEnBD(reserva.getCliente().getCodigo())) {
                        dao.insertarCliente(reserva.getCliente());
                    }
                    dao.insertarReserva(reserva);
                    cargarReservas();
                    mostrarInformacion("Solicitud registrada", "La solicitud se guardó correctamente.");
                } catch (RuntimeException e) {
                    mostrarError("No se pudo registrar la solicitud", e.getMessage());
                }
            });
        } catch (RuntimeException e) {
            mostrarError("No se pudo abrir el formulario", e.getMessage());
        }
    }

    @FXML
    private void editarReserva() {
        ReservaFoto seleccionada = tablaReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarInformacion("Selecciona una solicitud", "Primero debes seleccionar una fila.");
            return;
        }

        try {
            Optional<ReservaFoto> resultado = mostrarFormulario(seleccionada);
            resultado.ifPresent(actualizada -> {
                try {
                    validarLimiteR2(actualizada, seleccionada.getCodigo());
                    if (!existeClienteEnBD(actualizada.getCliente().getCodigo())) {
                        dao.insertarCliente(actualizada.getCliente());
                    }
                    dao.actualizarReserva(actualizada);
                    cargarReservas();
                    mostrarInformacion("Solicitud actualizada", "Los cambios se guardaron correctamente.");
                } catch (RuntimeException e) {
                    mostrarError("No se pudo actualizar la solicitud", e.getMessage());
                }
            });
        } catch (RuntimeException e) {
            mostrarError("No se pudo abrir el formulario", e.getMessage());
        }
    }

    @FXML
    private void eliminarReserva() {
        ReservaFoto seleccionada = tablaReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarInformacion("Selecciona una solicitud", "Primero debes seleccionar una fila.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar la solicitud " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText("Esta acción no se puede deshacer.");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                dao.eliminarReserva(seleccionada.getCodigo());
                cargarReservas();
                mostrarInformacion("Solicitud eliminada", "La solicitud fue eliminada.");
            } catch (RuntimeException e) {
                mostrarError("No se pudo eliminar la solicitud", e.getMessage());
            }
        }
    }

    private Optional<ReservaFoto> mostrarFormulario(ReservaFoto existente) {
        Dialog<ReservaFoto> dialogo = new Dialog<>();
        dialogo.setTitle(existente == null ? "Registrar solicitud" : "Editar solicitud");
        dialogo.setHeaderText(existente == null ? "Ingresa los datos de la solicitud" :
                "Modifica los datos. El código no se puede cambiar.");
        ButtonType botonGuardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialogo.getDialogPane().getButtonTypes().addAll(botonGuardar, ButtonType.CANCEL);

        GridPane formulario = new GridPane();
        formulario.setHgap(10);
        formulario.setVgap(8);
        formulario.setPadding(new Insets(12));

        TextField txtCodigo = new TextField(existente == null ? siguienteCodigoReserva() : existente.getCodigo());
        txtCodigo.setEditable(false);
        ComboBox<String> cmbTipo = new ComboBox<>(FXCollections.observableArrayList("Retrato", "Producto"));
        cmbTipo.setMaxWidth(Double.MAX_VALUE);
        ComboBox<Cliente> cmbCliente = new ComboBox<>();
        cmbCliente.setMaxWidth(Double.MAX_VALUE);
        cmbCliente.setItems(FXCollections.observableArrayList(dao.listarClientes()));
        cmbCliente.setConverter(new StringConverter<Cliente>() {
            @Override public String toString(Cliente cliente) {
                return cliente == null ? "" : cliente.getCodigo() + " - " + cliente.getNombre();
            }
            @Override public Cliente fromString(String texto) { return null; }
        });
        CheckBox chkNuevoCliente = new CheckBox("Registrar un cliente nuevo");
        TextField txtNombre = new TextField();
        TextField txtCorreo = new TextField();
        TextField txtDescripcion = new TextField();
        TextField txtSesiones = new TextField();
        ComboBox<String> cmbEstado = new ComboBox<>(FXCollections.observableArrayList(
                ReservaFoto.PENDIENTE, ReservaFoto.EN_PROCESO, ReservaFoto.FINALIZADA));
        TextField txtPersonas = new TextField();
        ComboBox<String> cmbFondo = new ComboBox<>(FXCollections.observableArrayList(
                Retrato.FONDO_SIMPLE, Retrato.FONDO_ESPECIAL));
        ComboBox<String> cmbEscala = new ComboBox<>(FXCollections.observableArrayList(
                Producto.ESCALA_PEQUENA, Producto.ESCALA_GRANDE));
        ComboBox<String> cmbEdicion = new ComboBox<>(FXCollections.observableArrayList(
                Producto.EDICION_BASICA, Producto.EDICION_AVANZADA));

        int fila = 0;
        formulario.addRow(fila++, new Label("Código:"), txtCodigo);
        formulario.addRow(fila++, new Label("Tipo:"), cmbTipo);
        formulario.addRow(fila++, new Label("Cliente:"), cmbCliente);
        formulario.add(chkNuevoCliente, 1, fila++);
        formulario.addRow(fila++, new Label("Nombre cliente:"), txtNombre);
        formulario.addRow(fila++, new Label("Correo cliente:"), txtCorreo);
        formulario.addRow(fila++, new Label("Descripción:"), txtDescripcion);
        formulario.addRow(fila++, new Label("Sesiones:"), txtSesiones);
        formulario.addRow(fila++, new Label("Estado:"), cmbEstado);
        formulario.addRow(fila++, new Label("Personas (retrato):"), txtPersonas);
        formulario.addRow(fila++, new Label("Fondo (retrato):"), cmbFondo);
        formulario.addRow(fila++, new Label("Escala (producto):"), cmbEscala);
        formulario.addRow(fila, new Label("Edición (producto):"), cmbEdicion);

        Runnable actualizarCampos = () -> {
            boolean retrato = "Retrato".equals(cmbTipo.getValue());
            txtPersonas.setDisable(!retrato);
            cmbFondo.setDisable(!retrato);
            cmbEscala.setDisable(retrato);
            cmbEdicion.setDisable(retrato);
        };
        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> actualizarCampos.run());
        chkNuevoCliente.selectedProperty().addListener((obs, anterior, nuevo) -> {
            cmbCliente.setDisable(nuevo);
            txtNombre.setDisable(!nuevo);
            txtCorreo.setDisable(!nuevo);
        });

        if (existente == null) {
            cmbTipo.setValue("Retrato");
            cmbEstado.setValue(ReservaFoto.PENDIENTE);
            txtSesiones.setText("1");
            txtPersonas.setText("1");
            cmbFondo.setValue(Retrato.FONDO_SIMPLE);
            cmbEscala.setValue(Producto.ESCALA_PEQUENA);
            cmbEdicion.setValue(Producto.EDICION_BASICA);
        } else {
            cmbTipo.setValue(existente.getTipo());
            cmbEstado.setValue(existente.getEstado());
            txtDescripcion.setText(existente.getDescripcion());
            txtSesiones.setText(String.valueOf(existente.getSesiones()));
            for (Cliente cliente : cmbCliente.getItems()) {
                if (cliente.getCodigo().equals(existente.getCliente().getCodigo())) {
                    cmbCliente.setValue(cliente);
                    break;
                }
            }
            if (existente instanceof Retrato) {
                Retrato retrato = (Retrato) existente;
                txtPersonas.setText(String.valueOf(retrato.getPersonas()));
                cmbFondo.setValue(retrato.getFondo());
            } else if (existente instanceof Producto) {
                Producto producto = (Producto) existente;
                cmbEscala.setValue(producto.getEscala());
                cmbEdicion.setValue(producto.getEdicion());
            }
        }
        txtNombre.setDisable(true);
        txtCorreo.setDisable(true);
        actualizarCampos.run();
        dialogo.getDialogPane().setContent(formulario);
        dialogo.getDialogPane().setPrefWidth(470);

        final ReservaFoto[] candidato = new ReservaFoto[1];
        Button boton = (Button) dialogo.getDialogPane().lookupButton(botonGuardar);
        boton.addEventFilter(ActionEvent.ACTION, evento -> {
            try {
                candidato[0] = construirReserva(existente, txtCodigo, cmbTipo, cmbCliente,
                        chkNuevoCliente, txtNombre, txtCorreo, txtDescripcion, txtSesiones,
                        cmbEstado, txtPersonas, cmbFondo, cmbEscala, cmbEdicion);
            } catch (RuntimeException e) {
                mostrarError("Revisa los datos", e.getMessage());
                evento.consume();
            }
        });
        dialogo.setResultConverter(botonPresionado -> {
            if (botonPresionado == botonGuardar && candidato[0] != null) {
                return candidato[0];
            }
            return null;
        });
        return dialogo.showAndWait();
    }

    private ReservaFoto construirReserva(ReservaFoto existente, TextField txtCodigo,
                                         ComboBox<String> cmbTipo, ComboBox<Cliente> cmbCliente, CheckBox chkNuevoCliente,
                                         TextField txtNombre, TextField txtCorreo, TextField txtDescripcion, TextField txtSesiones,
                                         ComboBox<String> cmbEstado, TextField txtPersonas, ComboBox<String> cmbFondo,
                                         ComboBox<String> cmbEscala, ComboBox<String> cmbEdicion) {

        Cliente cliente;
        if (chkNuevoCliente.isSelected()) {
            cliente = new Cliente(dao.siguienteCodigoCliente(), txtNombre.getText(), txtCorreo.getText());
        } else {
            cliente = cmbCliente.getValue();
            if (cliente == null) throw new IllegalArgumentException("Debes seleccionar un cliente.");
        }

        String codigo = txtCodigo.getText();
        String descripcion = txtDescripcion.getText();
        int sesiones = Integer.parseInt(txtSesiones.getText().trim());
        String estado = cmbEstado.getValue();

        if ("Retrato".equals(cmbTipo.getValue())) {
            int personas = Integer.parseInt(txtPersonas.getText().trim());
            return new Retrato(codigo, descripcion, sesiones, estado, cliente, personas, cmbFondo.getValue());
        } else if ("Producto".equals(cmbTipo.getValue())) {
            return new Producto(codigo, descripcion, sesiones, estado, cliente,
                    cmbEscala.getValue(), cmbEdicion.getValue());
        }
        throw new IllegalArgumentException("Selecciona el tipo de solicitud.");
    }

    private void validarLimiteR2(ReservaFoto reserva, String codigoActual) {
        int cantidad = 0;
        for (ReservaFoto otra : dao.listarReservas()) {
            boolean mismoCliente = otra.getCliente().getCodigo().equals(reserva.getCliente().getCodigo());
            boolean esOtraSolicitud = codigoActual == null || !otra.getCodigo().equals(codigoActual);
            if (mismoCliente && esOtraSolicitud) cantidad++;
        }
        if (cantidad >= 5) {
            throw new IllegalArgumentException("El cliente ya tiene cinco solicitudes registradas. No puede agregar otra.");
        }
    }

    private boolean existeClienteEnBD(String codigo) {
        for (Cliente cliente : dao.listarClientes()) {
            if (cliente.getCodigo().equals(codigo)) return true;
        }
        return false;
    }

    private String siguienteCodigoReserva() {
        try {
            return dao.siguienteCodigoReserva();
        } catch (RuntimeException e) {
            mostrarError("No se pudo generar el código", e.getMessage());
            return "FOT-0001";
        }
    }

    private void mostrarInformacion(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje == null ? "Ocurrió un error inesperado." : mensaje);
        alerta.showAndWait();
    }
}
