module cl.duoc.examen {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.compiler;

    opens cl.duoc.examen to javafx.fxml;
    exports cl.duoc.examen;
}