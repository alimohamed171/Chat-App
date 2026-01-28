package com.iti.jets.client.util;

import com.iti.jets.client.ClientMain;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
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
    private static final String GROUP_CHAT_FXML = "/fxml/create-group-chat-view";

    // CSS path
    private static final String STYLESHEET = "/styles/styles.css";
    private static final String EMPTY_STATE_STYLESHEET = "/styles/empty-state-styles.css";
    private static final String SETTINGS_STYLESHEET = "/styles/settings-style.css";
    private static final String GROUP_CHAT_STYLESHEET="/styles/group-chat-styles.css";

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
        loadScene(LOGIN_FXML, "ChatApp - Login");
    }

    public void showRegister() throws Exception {
        loadScene(REGISTER_FXML, "ChatApp - Register");
    }

    public void showChat() throws Exception {
        loadScene(CHAT_FXML, "ChatApp - Chat Room");
    }

    public void showCreateGroup() throws Exception {
        loadScene(GROUP_CHAT_FXML, "Create Group Chat");
    }

    private void loadScene(String fxml, String title) throws Exception {
        Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource(fxml)));
        Scene scene = new Scene(root, DEFAULT_WIDTH, DEFAULT_HEIGHT);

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
                        .toExternalForm()
        );

        primaryStage.setTitle(title);
        primaryStage.setScene(scene);

        if (!primaryStage.isShowing()) {
            primaryStage.show();
        }
    }
}
