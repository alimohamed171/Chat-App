module com.iti.jets.client {
    requires com.iti.jets.common;

    requires javafx.controls;
    requires javafx.fxml;
    requires java.rmi;
    requires java.desktop;
    requires java.prefs;

    opens com.iti.jets.client to javafx.fxml, javafx.graphics;
    opens com.iti.jets.client.controller to javafx.fxml;
    opens com.iti.jets.client.controller.group to javafx.fxml;
    opens com.iti.jets.client.controller.auth to javafx.fxml;
    opens com.iti.jets.client.controller.contact to javafx.fxml;
    opens com.iti.jets.client.controller.home to javafx.fxml;
    opens com.iti.jets.client.controller.profile to javafx.fxml;
}
