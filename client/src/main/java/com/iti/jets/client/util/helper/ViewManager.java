package com.iti.jets.client.util.helper;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.util.Objects;

public class ViewManager {

    private static ViewManager instance;
    private Stage primaryStage;

    // Screen dimensions
    private static final int DEFAULT_WIDTH = 900;
    private static final int DEFAULT_HEIGHT = 600;

    // FXML paths
    private static final String LOGIN_FXML = "/fxml/login-view.fxml";
    private static final String REGISTER_FXML = "/fxml/register-view.fxml";
    private static final String CHAT_FXML = "/fxml/chat-view.fxml";
    private static final String SPLASH_FXML = "/fxml/splash-view.fxml";

    // CSS path
    private static final String STYLESHEET = "/styles/styles.css";
    private static final String EMPTY_STATE_STYLESHEET = "/styles/empty-state-styles.css";
    private static final String SETTINGS_STYLESHEET = "/styles/settings-style.css";
    private static final String GROUP_CHAT_STYLESHEET = "/styles/group-chat-styles.css";
    private static final String SPLASH_STYLESHEET = "/styles/splash-styles.css";

    // Single-tone
    private ViewManager() {
    }

    /**
     * Initialize ViewManager with primary stage
     */
    public static void initialize(Stage stage) {
        if (instance == null) {
            instance = new ViewManager();
        }
        instance.primaryStage = stage;
    }

    /**
     * Get ViewManager instance
     */
    public static ViewManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("ViewManager not initialized. Call initialize() first.");
        }
        return instance;
    }

    public void showLogin() throws Exception {
        loadScene(LOGIN_FXML, "JetChat - Login");
    }

    public void showRegister() throws Exception {
        loadScene(REGISTER_FXML, "JetChat - Register");
    }

    public void showChat() throws Exception {
        loadScene(CHAT_FXML, "JetChat - Chat Room");
    }

    public void showSplash() throws Exception {
        loadScene(SPLASH_FXML, "JetChat - Welcome", true);
    }


    private void loadScene(String fxml, String title, boolean isSplash) throws Exception {
        Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource(fxml)));

        Scene scene = null;

        if (isSplash) {
            scene = new Scene(root, 600, 700);
        } else {
            scene = new Scene(root, DEFAULT_WIDTH, DEFAULT_HEIGHT);
        }

        scene.getStylesheets().addAll(Objects.requireNonNull(getClass()
                                .getResource(STYLESHEET))
                        .toExternalForm(),
                Objects.requireNonNull(getClass()
                                .getResource(EMPTY_STATE_STYLESHEET))
                        .toExternalForm(),
                Objects.requireNonNull(getClass()
                                .getResource(SETTINGS_STYLESHEET))
                        .toExternalForm(),
                Objects.requireNonNull(getClass()
                                .getResource(GROUP_CHAT_STYLESHEET))
                        .toExternalForm(),
                Objects.requireNonNull(getClass()
                                .getResource(SPLASH_STYLESHEET))
                        .toExternalForm()
        );

        primaryStage.getIcons().add(
                new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/logo.png")))
        );

        primaryStage.setTitle(title);
        primaryStage.setScene(scene);
        primaryStage.setResizable(!isSplash);

        if (!primaryStage.isShowing()) {
            primaryStage.show();
        }
    }

    private void loadScene(String fxml, String title) throws Exception {
        loadScene(fxml, title, false);
    }
}