module org.example.rentagames {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires org.kordamp.bootstrapfx.core;
    requires java.sql;

    opens org.example.rentagames to javafx.fxml;
    exports org.example.rentagames;

    // Modulos para evitar errores al abrir el programa
    opens org.example.rentagames.controller to javafx.fxml;   // nueva
}