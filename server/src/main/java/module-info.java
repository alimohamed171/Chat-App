module com.iti.jets.server {

    /* Java & RMI */
    requires java.rmi;
    requires java.sql;

    /* Your modules */
    requires com.iti.jets.common;

    /* Third-party */
    requires com.zaxxer.hikari;
    requires jbcrypt;

    /* JavaFX */
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    exports com.iti.jets.server;

    exports com.iti.jets.server.ui;

    opens com.iti.jets.server to javafx.graphics;
    opens com.iti.jets.server.ui to javafx.fxml;
}
