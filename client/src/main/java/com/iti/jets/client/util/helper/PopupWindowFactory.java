package com.iti.jets.client.util.helper;

import com.iti.jets.client.ClientMain;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;
import java.util.function.Consumer;

public class PopupWindowFactory {
    private static final String STYLESHEET = "/styles/styles.css";
    private static final String EMPTY_STATE_STYLESHEET = "/styles/empty-state-styles.css";
    private static final String SETTINGS_STYLESHEET = "/styles/settings-style.css";
    private static final String GROUP_CHAT_STYLESHEET = "/styles/group-chat-styles.css";

    public static <T> T showPopUpWindow(
            String title,
            String fxmlPath,
            Consumer<T> controllerInitializer
    ) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    ClientMain.class.getResource(fxmlPath)
            );

            Parent root = loader.load();
            T controller = loader.getController();

            if (controllerInitializer != null) {
                controllerInitializer.accept(controller);
            }

            Scene scene = new Scene(root);

            applyCommonStyles(scene);

            Stage stage = new Stage();
            stage.getIcons().add(
                    new Image(Objects.requireNonNull(ClientMain.class.getResourceAsStream("/images/logo.png")))
            );

            stage.setTitle(title);
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setResizable(false);
            stage.showAndWait();

            return controller;

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void applyCommonStyles(Scene scene) {
        scene.getStylesheets().addAll(
                Objects.requireNonNull(
                        ClientMain.class.getResource(STYLESHEET)
                ).toExternalForm(),
                Objects.requireNonNull(
                        ClientMain.class.getResource(GROUP_CHAT_STYLESHEET)
                ).toExternalForm(),
                Objects.requireNonNull(
                        ClientMain.class.getResource(EMPTY_STATE_STYLESHEET)
                ).toExternalForm()
        );
    }

    public static void showPopUpWindow(String title, String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(ClientMain.class.getResource(fxmlPath));
            Parent root = loader.load();
            Scene scene = new Scene(root);


            Stage stage = new Stage();
            stage.getIcons().add(
                    new Image(Objects.requireNonNull(ClientMain.class.getResourceAsStream("/images/logo.png")))
            );

            stage.setTitle(title);
            applyCommonStyles(scene);
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setResizable(false);
            stage.showAndWait();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
