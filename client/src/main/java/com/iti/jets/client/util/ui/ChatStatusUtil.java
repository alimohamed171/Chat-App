package com.iti.jets.client.util.ui;

import com.iti.jets.common.dto.model.UserDTO;
import com.iti.jets.common.enums.UserStatus;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;

public final class ChatStatusUtil {

    private ChatStatusUtil() {
    }
    public static Color getStatusColor(UserDTO user) {
        // If user appears offline, always show gray
        if (user.isAppearOffline()) {
            return Color.GRAY;
        }
        return mapStatusToColor(user.getUserStatus());
    }

    public static void updateChatHeaderStatus(Label chatHeaderStatus, UserDTO user) {
        String text = getStatusText(user);
        Color color = getStatusColor(user);

        chatHeaderStatus.setText(text);
        chatHeaderStatus.setTextFill(color);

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
    public static Color mapStatusToColor(UserStatus status) {
        return switch (status) {
            case AVAILABLE -> Color.GREEN;
            case BUSY -> Color.RED;
            case AWAY -> Color.ORANGE;
            case OFFLINE -> Color.GRAY;
        };
    }
}