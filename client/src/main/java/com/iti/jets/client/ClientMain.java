package com.iti.jets.client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ClientMain extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        showRegister(); // default screen
    }


    public static void showLogin() throws Exception {
        loadScene(
                "/fxml/login-view.fxml",
                "ChatApp - Login"
        );
    }

    public static void showRegister() throws Exception {
        loadScene(
                "/fxml/register-view.fxml",
                "ChatApp - Register"
        );
    }

    public static void showChat() throws Exception {
        loadScene(
                "/fxml/chat-view.fxml",
                "ChatApp - Chat Room"
        );
    }


    private static void loadScene(String fxml, String title) throws Exception {
        Parent root = FXMLLoader.load(ClientMain.class.getResource(fxml));
        Scene scene = new Scene(root, 900, 600);
        scene.getStylesheets().add(
                ClientMain.class
                        .getResource("/styles/styles.css")
                        .toExternalForm()
        );
        primaryStage.setTitle(title);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
