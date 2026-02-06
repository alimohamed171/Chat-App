package com.iti.jets.client.util.helper;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;

import java.util.Optional;

/**
 * Utility class for showing JavaFX alerts in a unified way.
 */
public final class AlertFactory {

    private AlertFactory() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Shows an alert dialog with custom font.
     *
     * @param type    the type of alert (ERROR, INFORMATION, CONFIRMATION, WARNING)
     * @param title   the alert title
     * @param message the message to display
     */
    public static void showAlert(AlertType type, String title, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null); // no header for clean UI
        alert.showAndWait();
    }

    // Wrapper methods
    public static void showError(String message) {
        showAlert(AlertType.ERROR, "Error", message);
    }

    public static boolean showConfirmation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        // Customize buttons
        ButtonType yesButton = new ButtonType("Yes", ButtonBar.ButtonData.YES);
        ButtonType noButton = new ButtonType("No", ButtonBar.ButtonData.NO);
        alert.getButtonTypes().setAll(yesButton, noButton);

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == yesButton;
    }

    public static void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);

        // Customize the dialog appearance for success
        alert.getDialogPane().getStyleClass().add("success-alert");

        alert.showAndWait();
    }
}