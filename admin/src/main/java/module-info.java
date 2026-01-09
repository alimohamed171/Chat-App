module com.iti.jets.admin {
    requires com.iti.jets.common;

    requires javafx.controls;
    requires javafx.fxml;
    requires java.rmi;

    opens com.iti.jets.admin.controller to javafx.fxml;
}
