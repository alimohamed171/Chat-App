package com.iti.jets.server;

import com.iti.jets.server.config.ServerDependencyContainer;
import com.iti.jets.server.controller.ServerController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ServerMain extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/server-view.fxml"));
        Parent root = loader.load();
        
        Scene scene = new Scene(root, 1000, 750);
        primaryStage.setTitle("Chat Server - Management Console");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(700);
        primaryStage.show();

        ServerDependencyContainer context = new ServerDependencyContainer();

        ServerController controller = loader.getController();
        controller.setApplicationContext(context);

        // Handle window close event
        primaryStage.setOnCloseRequest(event -> {
            // Get controller and stop server if running
                controller.stopServer();
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}