package com.iti.jets.client.controller;

import com.iti.jets.client.service.NotificationItem;
import com.iti.jets.client.util.ui.NotificationService;
import com.iti.jets.client.util.ui.TimeUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class NotificationController {

    @FXML
    private VBox notificationList;

    @FXML
    public void initialize() {
        loadNotifications();
    }

    private void loadNotifications() {
        notificationList.getChildren().clear();

        for (NotificationItem n : NotificationService.getAll()) {
            Label label = new Label(
                    n.getMessage() + "\n" +
                            TimeUtil.formatMessageTime(n.getTime())
            );
            label.getStyleClass().add("notification-item");
            notificationList.getChildren().add(label);
        }
    }

    @FXML
    private void handleClearNotifications() {
        NotificationService.clear();
        notificationList.getChildren().clear();
    }
}
