package cl.duoc.examen.controller;

import cl.duoc.examen.model.Cliente;
import cl.duoc.examen.model.ReservaFoto;
import cl.duoc.examen.navigation.Navegador;
import cl.duoc.examen.repository.FotoLumenRepository;
import cl.duoc.examen.util.Dialogos;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.HashMap;
import java.util.Map;

public class ClienteController {

    @FXML
    private TextField txtBuscar;
    @FXML
    private TableView<Cliente> tablaClientes;
    @FXML
    private TableColumn<Cliente, String> colCodigo;
    @FXML
    private TableColumn<Cliente, String> colNombre;
    @FXML
    private TableColumn<Cliente, String> colCorreo;
    @FXML
    private TableColumn<Cliente, Integer> colSolicitudes;

    @FXML
    private Label lblModo;
    @FXML
    private TextField txtCodigo;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtCorreo;
    @FXML
    private Label lblResumen;
    @FXML
    private Label lblCantidad;

    @FXML
    private Button btnRegistrar;
    @FXML
    private Button btnActualizar;
    @FXML
    private Button btnEliminar;
    @FXML
    private Button btnLimpiar;
    @FXML
    private Button btnVolver;
    @FXML
    private Button btnVerSolicitudes;
    @FXML
    private Button btnNuevaSolicitud;

    private final FotoLumenRepository repositorio;
    private final Navegador navegador;

    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();
    private final Map<String, Integer> solicitudesPorCliente = new HashMap<>();
    private FilteredList<Cliente> clientesFiltrados;
    private Cliente clienteEnEdicion;

    /** El Navegador crea este controlador entregándole el repository y a sí mismo. */
    public ClienteController(FotoLumenRepository repositorio, Navegador navegador) {
        this.repositorio = repositorio;
        this.navegador = navegador;
    }

    @FXML
    public void initialize() {
        configurarTabla();
        configurarBusqueda();
        configurarBotones();
    }

    // --------------------
    // vista de solicitudes

    // ---------------------------------

    /**
     * Punto de entrada de datos desde {@link FotoLumenController}. Se llama cada vez que se abre
     * esta vista: recarga los clientes y deja seleccionado (y cargado en el formulario) al recibido.
     *
     * @param cliente cliente con el que se estaba trabajando (puede ser null)
     */
    public void recibirCliente(Cliente cliente) {
        txtBuscar.clear();
        try {
            recargar();
        } catch (RuntimeException e) {
            Dialogos.error(btnRegistrar, "No se pudieron cargar los clientes", detalle(e));
        }
        limpiarFormulario();
        if (cliente != null) seleccionarPorCodigo(cliente.getCodigo());
    }

    // -----------------------
    // Configuracion
    // ---------------------------------------

    private void configurarTabla() {
        colCodigo.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getCodigo()));
        colNombre.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getNombre()));
        colCorreo.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getCorreo()));
        colSolicitudes.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(
                solicitudesPorCliente.getOrDefault(d.getValue().getCodigo(), 0)));

        tablaClientes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                cargarEnFormulario(seleccionado);
            } else if (clienteEnEdicion != null) {
                limpiarFormulario();
            }
        });
    }

    private void configurarBusqueda() {
        clientesFiltrados = new FilteredList<>(clientes, c -> true);
        SortedList<Cliente> ordenados = new SortedList<>(clientesFiltrados);
        ordenados.comparatorProperty().bind(tablaClientes.comparatorProperty());
        tablaClientes.setItems(ordenados);
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> {
            String texto = nuevo == null ? "" : nuevo.trim().toLowerCase();
            clientesFiltrados.setPredicate(c -> texto.isEmpty()
                    || c.getCodigo().toLowerCase().contains(texto)
                    || c.getNombre().toLowerCase().contains(texto)
                    || c.getCorreo().toLowerCase().contains(texto));
            actualizarCantidad();
        });
    }

    private void configurarBotones() {
        BooleanBinding sinSeleccion = tablaClientes.getSelectionModel().selectedItemProperty().isNull();
        btnRegistrar.disableProperty().bind(sinSeleccion.not());
        btnActualizar.disableProperty().bind(sinSeleccion);
        btnEliminar.disableProperty().bind(sinSeleccion);
        btnVerSolicitudes.disableProperty().bind(sinSeleccion);
        btnNuevaSolicitud.disableProperty().bind(sinSeleccion);
    }

    // -----------------------------
    // gestion de clientes
    // --------------------------------------

    @FXML
    private void registrarCliente() {
        try {
            String codigo = texto(txtCodigo).toUpperCase();
            if (!Cliente.esCodigoValido(codigo)) {
                throw new IllegalArgumentException("El código del cliente debe tener formato ENT-0001.");
            }
            Cliente nuevo = leerDatos(codigo);
            repositorio.registrar(nuevo);
            recargar();
            limpiarFormulario();
            Dialogos.informacion(btnRegistrar, "Cliente registrado",
                    "El cliente " + nuevo.getNombre() + " se registró correctamente.");
        } catch (RuntimeException e) {
            Dialogos.error(btnRegistrar, "No se pudo registrar el cliente", detalle(e));
        }
    }

    @FXML
    private void actualizarCliente() {
        if (clienteEnEdicion == null) {
            Dialogos.informacion(btnActualizar, "Selecciona un cliente",
                    "Primero debes seleccionar un cliente de la tabla.");
            return;
        }
        String codigo = clienteEnEdicion.getCodigo();
        try {
            Cliente actualizado = leerDatos(codigo);
            repositorio.actualizar(actualizado);
            recargar();
            seleccionarPorCodigo(codigo);
            Dialogos.informacion(btnActualizar, "Cliente actualizado",
                    "Los datos del cliente se guardaron correctamente.");
        } catch (RuntimeException e) {
            Dialogos.error(btnActualizar, "No se pudo actualizar el cliente", detalle(e));
        }
    }

    @FXML
    private void eliminarCliente() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Dialogos.informacion(btnEliminar, "Selecciona un cliente",
                    "Primero debes seleccionar un cliente de la tabla.");
            return;
        }
        boolean confirmada = Dialogos.confirmar(btnEliminar, "Confirmar eliminación",
                "¿Eliminar al cliente " + seleccionado.getNombre() + "?",
                "Esta acción no se puede deshacer.", true);
        if (!confirmada) return;
        try {
            repositorio.eliminar(seleccionado);
            recargar();
            limpiarFormulario();
            Dialogos.informacion(btnEliminar, "Cliente eliminado", "El cliente fue eliminado.");
        } catch (RuntimeException e) {
            Dialogos.error(btnEliminar, "No se pudo eliminar el cliente", detalle(e));
        }
    }

    @FXML
    private void limpiarFormulario() {
        clienteEnEdicion = null;
        tablaClientes.getSelectionModel().clearSelection();
        txtCodigo.setText(codigoSugerido());
        txtCodigo.setDisable(false);
        txtNombre.clear();
        txtCorreo.clear();
        lblModo.setText("Nuevo cliente");
        lblResumen.setText("Selecciona un cliente para ver su resumen.");
    }

    // ------------------------------------------------------------------
    // Navegación: devolver datos a la vista de solicitudes
    // ------------------------------------------------------------------

    @FXML
    private void volver() {
        navegador.irASolicitudes();
    }

    @FXML
    private void verSolicitudes() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            navegador.irASolicitudes(seleccionado, Navegador.UsoCliente.FILTRAR_SOLICITUDES);
        }
    }

    @FXML
    private void nuevaSolicitud() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) return;
        try {
            if (repositorio.contarReservas(seleccionado) >= FotoLumenRepository.LIMITE_SOLICITUDES_POR_CLIENTE) {
                Dialogos.informacion(btnNuevaSolicitud, "Límite alcanzado",
                        seleccionado.getNombre() + " ya tiene cinco solicitudes registradas. No puede agregar otra.");
                return;
            }
        } catch (RuntimeException e) {
            Dialogos.error(btnNuevaSolicitud, "No se pudo validar el cliente", detalle(e));
            return;
        }
        navegador.irASolicitudes(seleccionado, Navegador.UsoCliente.NUEVA_SOLICITUD);
    }

    private void recargar() {
        clientes.setAll(repositorio.listarClientes());
        solicitudesPorCliente.clear();
        for (ReservaFoto reserva : repositorio.buscarReservas()) {
            solicitudesPorCliente.merge(reserva.getCliente().getCodigo(), 1, Integer::sum);
        }
        tablaClientes.refresh();
        actualizarCantidad();
    }

    private void cargarEnFormulario(Cliente cliente) {
        clienteEnEdicion = cliente;
        txtCodigo.setText(cliente.getCodigo());
        txtCodigo.setDisable(true);   // el código no se puede cambiar
        txtNombre.setText(cliente.getNombre());
        txtCorreo.setText(cliente.getCorreo());
        lblModo.setText("Editar cliente");
        try {
            lblResumen.setText("Solicitudes: " + repositorio.contarReservas(cliente)
                    + "   ·   Valor total: $" + String.format("%,d", repositorio.calcularValorTotal(cliente)));
        } catch (RuntimeException e) {
            lblResumen.setText("Resumen no disponible.");
        }
    }

    private void seleccionarPorCodigo(String codigo) {
        for (Cliente cliente : tablaClientes.getItems()) {
            if (cliente.getCodigo().equals(codigo)) {
                tablaClientes.getSelectionModel().select(cliente);
                tablaClientes.scrollTo(cliente);
                return;
            }
        }
    }

    private Cliente leerDatos(String codigo) {
        String correo = texto(txtCorreo);
        if (!Cliente.esCorreoValido(correo)) {
            throw new IllegalArgumentException("Ingresa un correo electrónico válido.");
        }
        return new Cliente(codigo, texto(txtNombre), correo);
    }

    private void actualizarCantidad() {
        lblCantidad.setText("Clientes: " + (clientesFiltrados == null ? clientes.size() : clientesFiltrados.size()));
    }

    private String codigoSugerido() {
        try {
            return repositorio.siguienteCodigoCliente();
        } catch (RuntimeException e) {
            return "";
        }
    }

    private String texto(TextField campo) {
        return campo.getText() == null ? "" : campo.getText().trim();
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
