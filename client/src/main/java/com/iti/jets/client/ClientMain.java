package com.iti.jets.client;

import com.iti.jets.client.util.ClientCleanup;
import com.iti.jets.client.util.ViewManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ClientMain extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        ViewManager.initialize(stage);
        ViewManager.getInstance().showRegister();  // Default screen
        
        // Handle window close event to unregister client
        stage.setOnCloseRequest(event -> {
            ClientCleanup.unregisterClient();
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}