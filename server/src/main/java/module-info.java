module com.iti.jets.server {
    requires java.rmi;
    requires java.sql;
    requires com.iti.jets.common;
    requires com.zaxxer.hikari;
    requires jbcrypt;
    requires org.mapstruct;
    requires com.fasterxml.jackson.databind;
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.protobuf;
    requires jakarta.mail;

    opens com.iti.jets.server to javafx.fxml, javafx.graphics;
    opens com.iti.jets.server.controller to javafx.fxml;
    opens com.iti.jets.server.model.entity to javafx.base;
    opens com.iti.jets.server.mapper to org.mapstruct;

}
