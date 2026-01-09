package com.iti.jets.admin.controller;

import javafx.fxml.FXML;
import javafx.scene.control.ListView;

import java.rmi.registry.LocateRegistry;

public class AdminController {

    @FXML
    private ListView<String> usersList;

    public void initialize() {
        try {
            UserService service = (UserService)
                LocateRegistry.getRegistry("localhost", 1099)
                .lookup("UserService");

            service.getAllUsers()
                   .forEach(u ->
                       usersList.getItems()
                                .add(u.getUsername() + " - " + u.getRole())
                   );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
