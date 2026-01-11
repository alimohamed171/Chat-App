module com.iti.jets.client {
    requires com.iti.jets.common;

    requires javafx.controls;
    requires javafx.fxml;
    requires java.rmi;
    requires java.desktop;

    opens com.iti.jets.client to javafx.fxml, javafx.graphics;
    opens com.iti.jets.client.presentation.controllers to javafx.fxml;
}
