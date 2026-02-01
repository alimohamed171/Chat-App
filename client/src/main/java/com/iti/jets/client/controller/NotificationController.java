package com.iti.jets.client.controller;

import com.iti.jets.client.service.NotificationItem;
import com.iti.jets.client.util.ui.NotificationService;
import com.iti.jets.client.util.ui.TimeUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class NotificationController {

    @FXML
    private VBox notificationList;

    @FXML
    public void initialize() {
        loadNotifications();
    }

    /**
     * Loads all notifications into the VBox.
     * Adds a "Delete" button to each notification to remove it individually.
     * Adds a separator between notifications.
     */
    private void loadNotifications() {
        notificationList.getChildren().clear();

        for (NotificationItem n : NotificationService.getAll()) {
            HBox container = new HBox(10); // spacing between label and button

            Label label = new Label(
                    n.getMessage() + "  " + TimeUtil.formatMessageTime(n.getTime())
            );
            label.getStyleClass().add("notification-item");

            container.getChildren().addAll(label);
            notificationList.getChildren().add(container);

            // Add a separator after each notification
            Separator separator = new Separator();
            notificationList.getChildren().add(separator);
        }
    }

    /**
     * Clears all notifications completely.
     */
    @FXML
    private void handleClearNotifications() {
        NotificationService.clear();
        notificationList.getChildren().clear();
    }
}
