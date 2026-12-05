module cl.duoc.examen {
    requires javafx.controls;
    requires javafx.fxml;


    opens cl.duoc.examen to javafx.fxml;
    exports cl.duoc.examen;
}