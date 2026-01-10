package com.iti.jets.client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ClientMain extends Application {

//    @Override
//    public void start(Stage stage) throws Exception {
//        FXMLLoader loader = new FXMLLoader(
//                getClass().getResource("/fxml/register.fxml")
//        );
//
//        Scene scene = new Scene(loader.load(), 400, 300);
//        stage.setTitle("User Client - Register");
//        stage.setScene(scene);
//        stage.show();
//    }

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        showLogin();
    }

    public static void showLogin() throws Exception {
        Parent root = FXMLLoader.load(ClientMain.class.getResource("/fxml/Login.fxml"));
        Scene scene = new Scene(root, 900, 600);
        scene.getStylesheets().add(ClientMain.class.getResource("/styles/styles.css").toExternalForm());
        primaryStage.setTitle("ChatApp - Login");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}