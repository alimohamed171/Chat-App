module com.iti.jets.client {
    requires com.iti.jets.common;

    requires javafx.controls;
    requires javafx.fxml;
    requires java.rmi;
    requires java.desktop;
    requires java.prefs;

    opens com.iti.jets.client to javafx.fxml, javafx.graphics;
    opens com.iti.jets.client.controller to javafx.fxml;
}
