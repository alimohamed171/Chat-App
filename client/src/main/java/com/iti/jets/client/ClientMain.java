package com.iti.jets.client;

import com.iti.jets.client.service.profile.UpdateStatusService;
import com.iti.jets.client.util.helper.ClientCleanup;
import com.iti.jets.client.util.helper.GlobalPreferences;
import com.iti.jets.client.util.helper.SessionManager;
import com.iti.jets.client.util.helper.ViewManager;
import com.iti.jets.common.enums.UserStatus;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

public class ClientMain extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        ViewManager.initialize(stage);

        String session = GlobalPreferences.getSession();
        if(session.isEmpty())
            ViewManager.getInstance().showLogin();
        else
            ViewManager.getInstance().showSplash();
        // Handle window close event to unregister client
        stage.setOnCloseRequest(event -> {
            if(SessionManager.getCurrentUser() != null)
            {
                UpdateStatusService updateStatusService = new UpdateStatusService();
                updateStatusService.updateStatus(UserStatus.OFFLINE);
                ClientCleanup.unregisterClient();
            }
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