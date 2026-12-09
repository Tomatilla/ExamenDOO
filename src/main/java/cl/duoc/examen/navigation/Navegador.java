package cl.duoc.examen.navigation;

import cl.duoc.examen.controller.ClienteController;
import cl.duoc.examen.controller.FotoLumenController;
import cl.duoc.examen.model.Cliente;
import cl.duoc.examen.repository.FotoLumenRepository;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.UncheckedIOException;

public class Navegador {
    public enum UsoCliente {
        FILTRAR_SOLICITUDES,
        NUEVA_SOLICITUD
    }

    private static final String RUTA_SOLICITUDES = "/cl/duoc/examen/tabla.fxml";
    private static final String RUTA_CLIENTES = "/cl/duoc/examen/clientes.fxml";
    private static final String RUTA_CSS = "/cl/duoc/examen/estilo.css";

    private static final String TITULO_SOLICITUDES = "Foto Lumen - Solicitudes";
    private static final String TITULO_CLIENTES = "Foto Lumen - Gestión de clientes";

    private final Stage ventana;
    private final FotoLumenRepository repositorio;

    private Scene escena;
    private Parent vistaSolicitudes;
    private Parent vistaClientes;
    private FotoLumenController controladorSolicitudes;
    private ClienteController controladorClientes;

    public Navegador(Stage ventana, FotoLumenRepository repositorio) {
        this.ventana = ventana;
        this.repositorio = repositorio;
    }

    public void iniciar() {
        irASolicitudes();
        ventana.show();
    }

    // ---------------------------------------------------------------------
    // la vista de solicitudes
    // ---------------------------------------------------------------------

    public void irASolicitudes() {
        irASolicitudes(null, null);
    }

    public void irASolicitudes(Cliente cliente, UsoCliente uso) {
        boolean primeraVez = vistaSolicitudes == null;
        if (primeraVez) {
            FXMLLoader cargador = nuevoCargador(RUTA_SOLICITUDES);
            cargador.setControllerFactory(tipo -> new FotoLumenController(repositorio, this));
            vistaSolicitudes = cargar(cargador);
            controladorSolicitudes = cargador.getController();
        } else {
            controladorSolicitudes.recibirCliente(cliente, uso);
        }
        mostrar(vistaSolicitudes, TITULO_SOLICITUDES);
    }

    // --------------------------------------------------------------
    // vista de clientes
    // -------------------------------------------------------------------

    /** Va a la vista de clientes sin cliente*/
    public void irAClientes() {
        irAClientes(null);
    }

    public void irAClientes(Cliente seleccionado) {
        if (vistaClientes == null) {
            FXMLLoader cargador = nuevoCargador(RUTA_CLIENTES);
            cargador.setControllerFactory(tipo -> new ClienteController(repositorio, this));
            vistaClientes = cargar(cargador);
            controladorClientes = cargador.getController();
        }
        controladorClientes.recibirCliente(seleccionado);
        mostrar(vistaClientes, TITULO_CLIENTES);
    }

    // ---------------------------------------------------------------------
    // Internos
    // ---------------------------------------------------------------------

    private FXMLLoader nuevoCargador(String ruta) {
        return new FXMLLoader(Navegador.class.getResource(ruta));
    }

    private Parent cargar(FXMLLoader cargador) {
        try {
            return cargador.load();
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo cargar la vista " + cargador.getLocation(), e);
        }
    }

    private void mostrar(Parent vista, String titulo) {
        if (escena == null) {
            escena = new Scene(vista, 1120, 760);
            escena.getStylesheets().add(Navegador.class.getResource(RUTA_CSS).toExternalForm());
            ventana.setScene(escena);
            ventana.setMinWidth(1000);
            ventana.setMinHeight(680);
        } else if (escena.getRoot() != vista) {
            escena.setRoot(vista);
        }
        ventana.setTitle(titulo);
    }
}
