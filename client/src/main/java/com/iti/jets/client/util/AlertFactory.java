package com.iti.jets.client.util;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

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

    public static void showInfo(String message) {
        showAlert(AlertType.INFORMATION, "Information", message);
    }

    public static void showSuccess(String message) {
        showAlert(AlertType.INFORMATION, "Success", message);
    }
}