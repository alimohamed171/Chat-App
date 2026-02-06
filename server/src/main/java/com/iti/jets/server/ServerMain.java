package com.iti.jets.server;

import com.iti.jets.server.config.DBConnection;
import com.iti.jets.server.config.ServerDependencyContainer;
import com.iti.jets.server.controller.AdminLoginController;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.util.Objects;

public class ServerMain extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        showLoginScreen(primaryStage);

        // Handle window close event to unregister client
        primaryStage.setOnCloseRequest(event -> {
            DBConnection.shutdown();
            // exit JavaFX and JVM
            Platform.exit();
            System.exit(0);
        });
    }

    private void showLoginScreen(Stage primaryStage) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/admin-login-view.fxml"));
            Parent root = loader.load();
            
            AdminLoginController controller = loader.getController();
            ServerDependencyContainer context = new ServerDependencyContainer();
            controller.setAdminService(context.getAdminBusinessService());
            controller.setStage(primaryStage);
            
            Scene scene = new Scene(root, 900, 600);

            scene.getStylesheets().addAll(Objects.requireNonNull(getClass()
                                    .getResource("/styles/styles.css"))
                            .toExternalForm()
            );

            primaryStage.getIcons().add(
                    new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/logo.png")))
            );

            primaryStage.setTitle("Chat Server - Admin Login");
            primaryStage.setScene(scene);
            primaryStage.setResizable(true);
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed to load login screen: " + e.getMessage());
        }
    }

    @Override
    public void stop() throws Exception {
        DBConnection.shutdown();
        // exit JavaFX and JVM
        Platform.exit();
        System.exit(0);
    }

    public static void main(String[] args) {
        launch(args);
    }
}