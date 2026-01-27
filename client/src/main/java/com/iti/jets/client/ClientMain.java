package com.iti.jets.client;

import com.iti.jets.client.util.ClientCleanup;
import com.iti.jets.client.service.UpdateStatusService;
import com.iti.jets.client.util.ViewManager;
import com.iti.jets.common.enums.UserStatus;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ClientMain extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        ViewManager.initialize(stage);
        ViewManager.getInstance().showLogin();

        // Handle window close event to unregister client
        stage.setOnCloseRequest(event -> {
            UpdateStatusService updateStatusService = new UpdateStatusService();
            updateStatusService.updateStatus(UserStatus.OFFLINE);
            ClientCleanup.unregisterClient();
            // exit JavaFX and JVM
            Platform.exit();
            System.exit(0);
        });
    }

    @Override
    public void stop() throws Exception {
        UpdateStatusService updateStatusService = new UpdateStatusService();
        updateStatusService.updateStatus(UserStatus.OFFLINE);
        super.stop();
        Platform.exit(); // ensures JavaFX stops
    }

    public static void main(String[] args) {
        launch(args);
    }
}