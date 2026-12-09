package cl.duoc.examen.util;

import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.layout.Region;
import javafx.stage.Window;

import java.util.Optional;

/** Cuadros de diaogo con el mismo estilo*/
public final class Dialogos {

    private static final String CSS = Dialogos.class
            .getResource("/cl/duoc/examen/estilo.css").toExternalForm();

    private Dialogos() {
    }

    public static void informacion(Node origen, String titulo, String mensaje) {
        crear(Alert.AlertType.INFORMATION, origen, titulo, null, mensaje).showAndWait();
    }

    public static void error(Node origen, String titulo, String mensaje) {
        String texto = (mensaje == null || mensaje.isBlank()) ? "Ocurrió un error inesperado." : mensaje;
        crear(Alert.AlertType.ERROR, origen, titulo, null, texto).showAndWait();
    }

    /**
     *  confirmacion
     *
     * true para acciones destructivas (el boton aceptar se muestra en rojo)
     * return true si la persona confirmo
     */
    public static boolean confirmar(Node origen, String titulo, String pregunta,
                                    String detalle, boolean peligrosa) {
        Alert alerta = crear(Alert.AlertType.CONFIRMATION, origen, titulo, pregunta, detalle);
        DialogPane panel = alerta.getDialogPane();
        Node cancelar = panel.lookupButton(ButtonType.CANCEL);
        if (cancelar != null) cancelar.getStyleClass().add("boton-secundario");
        Node aceptar = panel.lookupButton(ButtonType.OK);
        if (aceptar != null) {
            aceptar.getStyleClass().add(peligrosa ? "boton-peligro" : "boton-primario");
        }
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.OK;
    }

    private static Alert crear(Alert.AlertType tipo, Node origen, String titulo,
                               String encabezado, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(encabezado);
        alerta.setContentText(mensaje);
        Window ventana = (origen != null && origen.getScene() != null)
                ? origen.getScene().getWindow() : null;
        if (ventana != null) alerta.initOwner(ventana);

        DialogPane panel = alerta.getDialogPane();
        panel.getStylesheets().add(CSS);
        panel.setMinHeight(Region.USE_PREF_SIZE);   // evita que el mensaje se corte con "..."
        panel.setPrefWidth(460);
        Node aceptar = panel.lookupButton(ButtonType.OK);
        if (aceptar != null && tipo != Alert.AlertType.CONFIRMATION) {
            aceptar.getStyleClass().add("boton-primario");
        }
        return alerta;
    }
}
