package com.iti.jets.server.ui;

import com.iti.jets.server.ServerManager;
import javafx.fxml.FXML;

public class ServerUIController {

    private final ServerManager serverManager = new ServerManager();

    @FXML
    private void startServer() {
        try {
            serverManager.startServer();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void stopServer() {
        try {
            serverManager.stopServer();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
