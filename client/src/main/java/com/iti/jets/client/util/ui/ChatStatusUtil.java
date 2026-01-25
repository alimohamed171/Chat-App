package com.iti.jets.client.util.ui;

import com.iti.jets.common.dto.model.UserDTO;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;

public final class ChatStatusUtil {

    private ChatStatusUtil() {
    }
    public static Color getStatusColor(UserDTO user) {
        // If user appears offline, always show gray
        if (user.isAppearOffline()) {
            return Color.web("#9ca3af");
        }

        // Otherwise, show actual status
        return switch (user.getUserStatus()) {
            case AVAILABLE -> Color.web("#22c55e"); // Green
            case BUSY -> Color.web("#ef4444");      // Red
            case AWAY -> Color.web("#f59e0b");      // Orange
            case OFFLINE -> Color.web("#9ca3af");   // Gray
        };
    }

    public static void updateChatHeaderStatus(Label chatHeaderStatus, UserDTO user) {
        String statusText;
        String statusColor;

        if (user.isAppearOffline()) {
            statusText = "Offline";
            statusColor = "#9ca3af";
        } else {
            switch (user.getUserStatus()) {
                case AVAILABLE:
                    statusText = "Online";
                    statusColor = "#22c55e";
                    break;
                case BUSY:
                    statusText = "Busy";
                    statusColor = "#ef4444";
                    break;
                case AWAY:
                    statusText = "Away";
                    statusColor = "#f59e0b";
                    break;
                case OFFLINE:
                default:
                    statusText = "Offline";
                    statusColor = "#9ca3af";
            }
        }

        chatHeaderStatus.setText(statusText);
        chatHeaderStatus.setStyle("-fx-text-fill: " + statusColor + ";");
    }

    public static String getStatusText(UserDTO user) {
        if (user.isAppearOffline()) {
            return "Offline";
        }
        return switch (user.getUserStatus()) {
            case AVAILABLE -> "Online";
            case BUSY -> "Busy";
            case AWAY -> "Away";
            case OFFLINE -> "Offline";
        };
    }
}