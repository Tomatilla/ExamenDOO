package cl.duoc.examen;

import cl.duoc.examen.navigation.Navegador;
import cl.duoc.examen.repository.FotoLumenRepository;
import javafx.application.Application;
import javafx.stage.Stage;

public class Launcher extends Application {
    @Override
    public void start(Stage primaryStage) {
        // Un unico repository compartido por todas las vistas, tengo sueño.
        Navegador navegador = new Navegador(primaryStage, new FotoLumenRepository());
        navegador.iniciar();
    }
}
