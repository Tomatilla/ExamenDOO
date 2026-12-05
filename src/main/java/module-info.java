module cl.duoc.examen {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens cl.duoc.examen to javafx.fxml;
    exports cl.duoc.examen;
}