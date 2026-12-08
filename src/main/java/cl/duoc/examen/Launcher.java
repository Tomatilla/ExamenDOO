package cl.duoc.examen;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Launcher extends Application{
    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader=new FXMLLoader(Launcher.class.getResource("/cl/duoc/examen/tabla.fxml"));
        Scene scene=new Scene(loader.load());
        scene.getStylesheets().add(Launcher.class.getResource("/cl/duoc/examen/estilo.css").toExternalForm());
        primaryStage.setScene(scene);primaryStage.setTitle("Foto Lumen - estudio fotografico");primaryStage.show();
    }
}
