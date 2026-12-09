package cl.duoc.examen.controller;

import cl.duoc.examen.model.Cliente;
import cl.duoc.examen.model.Producto;
import cl.duoc.examen.model.ReservaFoto;
import cl.duoc.examen.model.Retrato;
import cl.duoc.examen.navigation.Navegador;
import cl.duoc.examen.repository.FotoLumenRepository;
import cl.duoc.examen.util.Dialogos;
import javafx.application.Platform;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.text.Normalizer;
import java.util.List;

/**
 * Controlador de la vista principal
 *
 */
public class FotoLumenController {

    private static final String TIPO_RETRATO = "Retrato";
    private static final String TIPO_PRODUCTO = "Producto";
    private static final List<String> CLASES_ESTADO =
            List.of("estado-pendiente", "estado-proceso", "estado-finalizada");

    @FXML
    private TextField txtBuscar;
    @FXML
    private ComboBox<Cliente> cmbBusCliente;
    @FXML
    private Button btnBuscar;
    @FXML
    private Button btnVerTodo;
    @FXML
    private Button btnClientes;

    @FXML
    private TableView<ReservaFoto> tablaReservas;
    @FXML
    private TableColumn<ReservaFoto, String> colCodigo;
    @FXML
    private TableColumn<ReservaFoto, String> colTipo;
    @FXML
    private TableColumn<ReservaFoto, String> colCliente;
    @FXML
    private TableColumn<ReservaFoto, String> colEstado;
    @FXML
    private TableColumn<ReservaFoto, Integer> colValor;

    @FXML
    private ComboBox<Cliente> cmbCliente;
    @FXML
    private TextField txtCodigoCli;
    @FXML
    private TextField txtNombreCli;
    @FXML
    private TextField txtCorreoCli;

    @FXML
    private ComboBox<String> cmbTipo;
    @FXML
    private TextField txtCodigo;
    @FXML
    private TextField txtDescripcion;
    @FXML
    private TextField txtSesiones;
    @FXML
    private TextField txtEstado;
    @FXML
    private TextField txtPersonas;
    @FXML
    private TextField txtFondo;
    @FXML
    private TextField txtEscala;
    @FXML
    private TextField txtEdicion;
    @FXML
    private Label lblPersonas;
    @FXML
    private Label lblFondo;
    @FXML
    private Label lblEscala;
    @FXML
    private Label lblEdicion;

    @FXML
    private Button btnRegistrar;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnEliminar;
    @FXML
    private Button btnLimpiar;
    @FXML
    private Label lblCantidad;

    private final FotoLumenRepository repositorio;
    private final Navegador navegador;
    private final ObservableList<ReservaFoto> reservas = FXCollections.observableArrayList();
    private FilteredList<ReservaFoto> reservasFiltradas;

    private ReservaFoto reservaEnEdicion;

    public FotoLumenController(FotoLumenRepository repositorio, Navegador navegador) {
        this.repositorio = repositorio;
        this.navegador = navegador;
    }
    @FXML
    public void initialize() {
        configurarCombos();
        configurarTabla();
        configurarBusqueda();
        configurarBotones();
        try {
            cargarClientes();
            cargarReservas();
        } catch (RuntimeException e) {
            String detalle = detalle(e);
            Platform.runLater(() -> Dialogos.error(btnRegistrar, "No se pudieron cargar los datos", detalle));
        }
        limpiarFormulario();
    }

    private void configurarCombos() {
        cmbTipo.setItems(FXCollections.observableArrayList(TIPO_RETRATO, TIPO_PRODUCTO));
        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> actualizarCamposSegunTipo());

        configurarCeldasCliente(cmbCliente, "Existente (o nuevo abajo)");
        configurarCeldasCliente(cmbBusCliente, "Todos");

        cmbCliente.valueProperty().addListener((obs, anterior, elegido) -> alElegirCliente(elegido));
        cmbBusCliente.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(dato ->
                new ReadOnlyStringWrapper(dato.getValue().getCodigo()));
        colTipo.setCellValueFactory(dato ->
                new ReadOnlyStringWrapper(dato.getValue().getTipo()));
        colCliente.setCellValueFactory(dato ->
                new ReadOnlyStringWrapper(dato.getValue().getCliente().getNombre()));
        colEstado.setCellValueFactory(dato ->
                new ReadOnlyStringWrapper(dato.getValue().getEstado()));
        colValor.setCellValueFactory(dato ->
                new ReadOnlyObjectWrapper<>(dato.getValue().calcularValor()));
        colValor.setCellFactory(columna -> new TableCell<ReservaFoto, Integer>() {
            @Override
            protected void updateItem(Integer valor, boolean vacio) {
                super.updateItem(valor, vacio);
                setText(vacio || valor == null ? null : "$" + String.format("%,d", valor));
            }
        });

        tablaReservas.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(ReservaFoto reserva, boolean vacio) {
                super.updateItem(reserva, vacio);
                pintarFila(this);
            }
        });

        tablaReservas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionada) -> {
            if (seleccionada != null) {
                cargarEnFormulario(seleccionada);
            } else if (reservaEnEdicion != null) {
                limpiarFormulario();
            }
        });
    }

    /** El color de cada fila según el estado lo define estilo.css mediante estas clases */
    private void pintarFila(TableRow<ReservaFoto> fila) {
        fila.getStyleClass().removeAll(CLASES_ESTADO);
        ReservaFoto reserva = fila.getItem();
        if (fila.isEmpty() || reserva == null) return;
        if (ReservaFoto.PENDIENTE.equals(reserva.getEstado())) {
            fila.getStyleClass().add("estado-pendiente");
        } else if (ReservaFoto.EN_PROCESO.equals(reserva.getEstado())) {
            fila.getStyleClass().add("estado-proceso");
        } else if (ReservaFoto.FINALIZADA.equals(reserva.getEstado())) {
            fila.getStyleClass().add("estado-finalizada");
        }
    }

    private void configurarBusqueda() {
        reservasFiltradas = new FilteredList<>(reservas, reserva -> true);
        SortedList<ReservaFoto> ordenadas = new SortedList<>(reservasFiltradas);
        ordenadas.comparatorProperty().bind(tablaReservas.comparatorProperty());
        tablaReservas.setItems(ordenadas);
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());
    }

    private void configurarBotones() {
        BooleanBinding sinSeleccion = tablaReservas.getSelectionModel().selectedItemProperty().isNull();
        btnEditar.disableProperty().bind(sinSeleccion);
        btnEliminar.disableProperty().bind(sinSeleccion);
        btnRegistrar.disableProperty().bind(sinSeleccion.not());
    }

    private void cargarClientes() {
        List<Cliente> datos = repositorio.listarClientes();
        String codigoFormulario = codigoDe(cmbCliente.getValue());
        String codigoBusqueda = codigoDe(cmbBusCliente.getValue());
        cmbCliente.setItems(FXCollections.observableArrayList(datos));
        cmbBusCliente.setItems(FXCollections.observableArrayList(datos));
        seleccionarPorCodigo(cmbCliente, codigoFormulario);
        seleccionarPorCodigo(cmbBusCliente, codigoBusqueda);
    }

    private void cargarReservas() {
        reservas.setAll(repositorio.buscarReservas());
        actualizarCantidad();
    }

    private void refrescarTodo() {
        reservaEnEdicion = null;
        cargarClientes();
        cargarReservas();
        limpiarFormulario();
    }

    private void actualizarCantidad() {
        if (lblCantidad != null) {
            lblCantidad.setText("Solicitudes: " + (reservasFiltradas == null
                    ? reservas.size() : reservasFiltradas.size()));
        }
    }

    @FXML
    private void buscar() {
        aplicarFiltro();
    }

    @FXML
    private void verTodo() {
        txtBuscar.clear();
        cmbBusCliente.setValue(null);
        aplicarFiltro();
    }

    private void aplicarFiltro() {
        if (reservasFiltradas == null) return;
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        Cliente cliente = cmbBusCliente.getValue();
        reservasFiltradas.setPredicate(reserva ->
                (texto.isEmpty() || reserva.getCodigo().toLowerCase().contains(texto))
                        && (cliente == null || reserva.getCliente().getCodigo().equals(cliente.getCodigo())));
        actualizarCantidad();
    }

    @FXML
    private void registrarReserva() {
        try {
            Cliente cliente = leerCliente();
            ReservaFoto reserva = leerReserva(cliente, null);
            if (cmbCliente.getValue() == null) {
                repositorio.registrar(cliente, reserva);   // cliente nuevo + su solicitud
            } else {
                repositorio.registrar(reserva);            // cliente existente
            }
            refrescarTodo();
            Dialogos.informacion(btnRegistrar, "Solicitud registrada", "La solicitud se guardó correctamente.");
        } catch (RuntimeException e) {
            Dialogos.error(btnRegistrar, "No se pudo registrar la solicitud", detalle(e));
        }
    }

    @FXML
    private void editarReserva() {
        if (reservaEnEdicion == null) {
            Dialogos.informacion(btnEditar, "Selecciona una solicitud", "Primero debes seleccionar una fila de la tabla.");
            return;
        }
        String codigoActual = reservaEnEdicion.getCodigo();
        try {
            Cliente cliente = leerCliente();
            ReservaFoto actualizada = leerReserva(cliente, codigoActual);
            if (cmbCliente.getValue() == null) {
                repositorio.registrar(cliente);
            }
            repositorio.actualizar(actualizada);
            refrescarTodo();
            Dialogos.informacion(btnEditar, "Solicitud actualizada", "Los cambios se guardaron correctamente.");
        } catch (RuntimeException e) {
            Dialogos.error(btnEditar, "No se pudo actualizar la solicitud", detalle(e));
        }
    }

    @FXML
    private void eliminarReserva() {
        ReservaFoto seleccionada = tablaReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Dialogos.informacion(btnEliminar, "Selecciona una solicitud", "Primero debes seleccionar una fila de la tabla.");
            return;
        }
        boolean confirmada = Dialogos.confirmar(btnEliminar, "Confirmar eliminación",
                "¿Eliminar la solicitud " + seleccionada.getCodigo() + "?",
                "Esta acción no se puede deshacer.", true);
        if (confirmada) {
            try {
                repositorio.eliminar(seleccionada);
                refrescarTodo();
                Dialogos.informacion(btnEliminar, "Solicitud eliminada", "La solicitud fue eliminada.");
            } catch (RuntimeException e) {
                Dialogos.error(btnEliminar, "No se pudo eliminar la solicitud", detalle(e));
            }
        }
    }

    // ------------------------------------------------------------
    // Navegacion
    // ----------------------------------------------------------

    @FXML
    private void irAClientes() {
        Cliente actual = cmbCliente.getValue() != null ? cmbCliente.getValue() : cmbBusCliente.getValue();
        navegador.irAClientes(actual);
    }

    public void recibirCliente(Cliente cliente, Navegador.UsoCliente uso) {
        try {
            refrescarTodo();
        } catch (RuntimeException e) {
            Dialogos.error(btnRegistrar, "No se pudieron cargar los datos", detalle(e));
            return;
        }
        if (cliente == null || uso == null) return;
        switch (uso) {
            case FILTRAR_SOLICITUDES -> seleccionarPorCodigo(cmbBusCliente, cliente.getCodigo());
            case NUEVA_SOLICITUD -> seleccionarPorCodigo(cmbCliente, cliente.getCodigo());
        }
    }

    @FXML
    private void limpiarFormulario() {
        reservaEnEdicion = null;
        tablaReservas.getSelectionModel().clearSelection();

        cmbCliente.setValue(null);
        txtCodigoCli.setText(codigoSugerido(true));
        txtNombreCli.clear();
        txtCorreoCli.clear();
        txtCodigoCli.setDisable(false);
        txtNombreCli.setDisable(false);
        txtCorreoCli.setDisable(false);

        txtCodigo.setText(codigoSugerido(false));
        txtCodigo.setDisable(false);
        cmbTipo.setValue(TIPO_RETRATO);
        txtDescripcion.clear();
        txtSesiones.setText("1");
        txtEstado.setText(ReservaFoto.PENDIENTE);
        valoresPorDefectoSegunTipo();
        actualizarCamposSegunTipo();
    }

    private void cargarEnFormulario(ReservaFoto reserva) {
        reservaEnEdicion = reserva;

        seleccionarPorCodigo(cmbCliente, reserva.getCliente().getCodigo());
        if (cmbCliente.getValue() == null) {   // el cliente no estaba en la lista cargada
            Cliente cliente = reserva.getCliente();
            txtCodigoCli.setText(cliente.getCodigo());
            txtNombreCli.setText(cliente.getNombre());
            txtCorreoCli.setText(cliente.getCorreo());
        }

        txtCodigo.setText(reserva.getCodigo());
        txtCodigo.setDisable(true);   // el código no se puede cambiar
        cmbTipo.setValue(reserva.getTipo());
        txtDescripcion.setText(reserva.getDescripcion());
        txtSesiones.setText(String.valueOf(reserva.getSesiones()));
        txtEstado.setText(reserva.getEstado());

        valoresPorDefectoSegunTipo();
        if (reserva instanceof Retrato) {
            Retrato retrato = (Retrato) reserva;
            txtPersonas.setText(String.valueOf(retrato.getPersonas()));
            txtFondo.setText(retrato.getFondo());
        } else if (reserva instanceof Producto) {
            Producto producto = (Producto) reserva;
            txtEscala.setText(producto.getEscala());
            txtEdicion.setText(producto.getEdicion());
        }
        actualizarCamposSegunTipo();
    }

    private void valoresPorDefectoSegunTipo() {
        txtPersonas.setText("1");
        txtFondo.setText(Retrato.FONDO_SIMPLE);
        txtEscala.setText(Producto.ESCALA_PEQUENA);
        txtEdicion.setText(Producto.EDICION_BASICA);
    }

    private void actualizarCamposSegunTipo() {
        boolean retrato = TIPO_RETRATO.equals(cmbTipo.getValue());
        boolean producto = TIPO_PRODUCTO.equals(cmbTipo.getValue());
        txtPersonas.setDisable(!retrato);
        txtFondo.setDisable(!retrato);
        txtEscala.setDisable(!producto);
        txtEdicion.setDisable(!producto);
        // solo se muestran los campos que corresponden al tipo elegido
        mostrar(retrato, lblPersonas, txtPersonas, lblFondo, txtFondo);
        mostrar(producto, lblEscala, txtEscala, lblEdicion, txtEdicion);
    }

    private void mostrar(boolean visible, javafx.scene.Node... nodos) {
        for (javafx.scene.Node nodo : nodos) {
            nodo.setVisible(visible);
            nodo.setManaged(visible);
        }
    }

    private void alElegirCliente(Cliente elegido) {
        boolean existente = elegido != null;
        if (existente) {
            txtCodigoCli.setText(elegido.getCodigo());
            txtNombreCli.setText(elegido.getNombre());
            txtCorreoCli.setText(elegido.getCorreo());
        }
        txtCodigoCli.setDisable(existente);
        txtNombreCli.setDisable(existente);
        txtCorreoCli.setDisable(existente);
    }

    private Cliente leerCliente() {
        Cliente elegido = cmbCliente.getValue();
        if (elegido != null) return elegido;

        String codigo = texto(txtCodigoCli).toUpperCase();
        if (!Cliente.esCodigoValido(codigo)) {
            throw new IllegalArgumentException("El código del cliente debe tener formato ENT-0001.");
        }
        String nombre = texto(txtNombreCli);
        if (nombre.isEmpty()) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio.");
        }
        String correo = texto(txtCorreoCli);
        if (!Cliente.esCorreoValido(correo)) {
            throw new IllegalArgumentException("Ingresa un correo electrónico válido.");
        }
        return new Cliente(codigo, nombre, correo);
    }

    private ReservaFoto leerReserva(Cliente cliente, String codigoFijo) {
        String codigo = codigoFijo != null ? codigoFijo : texto(txtCodigo).toUpperCase();
        String descripcion = txtDescripcion.getText();
        int sesiones = leerEntero(txtSesiones, "Las sesiones");
        String estado = leerOpcion(txtEstado, "El estado",
                ReservaFoto.PENDIENTE, ReservaFoto.EN_PROCESO, ReservaFoto.FINALIZADA);

        String tipo = cmbTipo.getValue();
        if (TIPO_RETRATO.equals(tipo)) {
            int personas = leerEntero(txtPersonas, "Las personas");
            String fondo = leerOpcion(txtFondo, "El fondo", Retrato.FONDO_SIMPLE, Retrato.FONDO_ESPECIAL);
            return new Retrato(codigo, descripcion, sesiones, estado, cliente, personas, fondo);
        } else if (TIPO_PRODUCTO.equals(tipo)) {
            String escala = leerOpcion(txtEscala, "La escala", Producto.ESCALA_PEQUENA, Producto.ESCALA_GRANDE);
            String edicion = leerOpcion(txtEdicion, "La edición", Producto.EDICION_BASICA, Producto.EDICION_AVANZADA);
            return new Producto(codigo, descripcion, sesiones, estado, cliente, escala, edicion);
        }
        throw new IllegalArgumentException("Selecciona el tipo de solicitud.");
    }

    private int leerEntero(TextField campo, String nombre) {
        try {
            return Integer.parseInt(texto(campo));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombre + " deben ser un número entero.");
        }
    }

    private String leerOpcion(TextField campo, String nombre, String... validas) {
        String ingresado = sinTildes(texto(campo));
        for (String valida : validas) {
            if (sinTildes(valida).equalsIgnoreCase(ingresado)) return valida;
        }
        throw new IllegalArgumentException(nombre + " no es válido. Opciones: " + String.join(" / ", validas) + ".");
    }

    private String sinTildes(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    private String texto(TextField campo) {
        return campo.getText() == null ? "" : campo.getText().trim();
    }

    private String codigoSugerido(boolean deCliente) {
        try {
            return deCliente ? repositorio.siguienteCodigoCliente() : repositorio.siguienteCodigoReserva();
        } catch (RuntimeException e) {
            return "";
        }
    }

    private String codigoDe(Cliente cliente) {
        return cliente == null ? null : cliente.getCodigo();
    }

    private void seleccionarPorCodigo(ComboBox<Cliente> combo, String codigo) {
        if (codigo != null) {
            for (Cliente cliente : combo.getItems()) {
                if (cliente.getCodigo().equals(codigo)) {
                    combo.setValue(cliente);
                    return;
                }
            }
        }
        combo.setValue(null);
    }

    private void configurarCeldasCliente(ComboBox<Cliente> combo, String textoVacio) {
        combo.setPromptText(textoVacio);
        combo.setButtonCell(crearCeldaCliente(textoVacio));
        combo.setCellFactory(lista -> crearCeldaCliente(""));
    }

    private ListCell<Cliente> crearCeldaCliente(String textoVacio) {
        return new ListCell<Cliente>() {
            @Override
            protected void updateItem(Cliente cliente, boolean vacio) {
                super.updateItem(cliente, vacio);
                setText(vacio || cliente == null ? textoVacio
                        : cliente.getCodigo() + " - " + cliente.getNombre());
            }
        };
    }

    private String detalle(RuntimeException e) {
        String mensaje = e.getMessage() == null ? "" : e.getMessage();
        Throwable causa = e.getCause();
        if (causa != null && causa.getMessage() != null && !mensaje.contains(causa.getMessage())) {
            mensaje = mensaje + "\n" + causa.getMessage();
        }
        return mensaje.isBlank() ? "Ocurrió un error inesperado." : mensaje;
    }
}
