module org.example.videocentral {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires org.kordamp.bootstrapfx.core;
    requires java.sql;

    opens org.example.videocentral to javafx.fxml;
    opens org.example.videocentral.controller to javafx.fxml;
    exports org.example.videocentral;
}